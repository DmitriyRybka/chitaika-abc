package ru.justfishka.chitaika.ui.lesson

import android.app.Application
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.data.LessonTask
import ru.justfishka.chitaika.data.TaskType
import ru.justfishka.chitaika.ui.components.BigButton
import ru.justfishka.chitaika.ui.components.Chip
import ru.justfishka.chitaika.ui.components.KeepScreenOn
import ru.justfishka.chitaika.ui.components.ListenRepeatBar
import ru.justfishka.chitaika.ui.components.SentenceView
import ru.justfishka.chitaika.ui.components.Stars
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.components.WordView
import ru.justfishka.chitaika.ui.components.highlightFor
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Coral
import ru.justfishka.chitaika.ui.theme.GraphemeColor
import ru.justfishka.chitaika.ui.theme.HighlightBg
import ru.justfishka.chitaika.ui.theme.Ink
import ru.justfishka.chitaika.ui.theme.Mint
import ru.justfishka.chitaika.ui.theme.Sky

/** Экран урока: шаги по очереди, «Слушать»/«Повторить», задания, история, итог. */
@Composable
fun LessonScreen(
    lessonId: String,
    instanceKey: String,
    onBack: () -> Unit,
    onNextLesson: (String) -> Unit
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: LessonViewModel = viewModel(
        key = instanceKey,
        factory = viewModelFactory { initializer { LessonViewModel(app, lessonId) } }
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val course = vm.course()
    val lesson = state.lesson

    KeepScreenOn() // экран не гаснет во время урока

    Column(Modifier.fillMaxSize()) {
        if (lesson == null || course == null) {
            TopBar("Урок не найден", onBack)
            Text("Не удалось загрузить урок «$lessonId».", Modifier.padding(20.dp))
            return@Column
        }
        val number = course.lessons.indexOfFirst { it.id == lesson.id } + 1
        TopBar("$number. ${lesson.title}", onBack) {
            Text("${state.index + 1}/${state.steps.size}", color = Color.White, modifier = Modifier.padding(end = 12.dp))
        }
        LinearProgressIndicator(
            progress = { (state.index + 1f) / state.steps.size.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Mint
        )

        // Содержимое шага
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val step = state.step) {
                is LessonStep.Review -> ReviewStep(step, vm)
                is LessonStep.NewSound -> NewSoundStep(step, vm)
                is LessonStep.Blending -> WordsStep(
                    title = "Читаем по звукам",
                    hint = "Нажми на слово — я прочитаю его по звукам",
                    words = step.words, selected = state.selectedWord, vm = vm, accent = lesson.phonicIds.toSet()
                )
                is LessonStep.SightWords -> WordsStep(
                    title = "👀 Слова-запоминалки",
                    hint = "Эти слова читаются не по правилам. Запомни их целиком!",
                    words = step.words, selected = state.selectedWord, vm = vm, accent = emptySet()
                )
                is LessonStep.Task -> TaskStep(step, state, course, vm)
                is LessonStep.StoryStep -> StoryStep(step, vm)
                is LessonStep.Finish -> FinishStep(
                    stars = step.stars,
                    hasNext = state.nextLessonId != null,
                    onNext = { state.nextLessonId?.let(onNextLesson) },
                    onMap = onBack,
                    onRestart = vm::restart
                )
                null -> Unit
            }
        }

        // Нижняя панель: Слушать / Повторить и навигация по шагам
        if (state.step !is LessonStep.Finish) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                ListenRepeatBar(onListen = vm::speakCurrent)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigButton(
                        "Назад", "◀", Color(0xFF9E9EB8), Modifier.weight(1f),
                        enabled = state.index > 0, onClick = vm::prev
                    )
                    BigButton(
                        "Дальше", "▶", Mint, Modifier.weight(1.4f),
                        enabled = state.canGoNext, onClick = vm::next
                    )
                }
            }
        }
    }
}

// ============================ Шаги ============================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewStep(step: LessonStep.Review, vm: LessonViewModel) {
    // Сегмент 0 — слово «Повторим», затем звуки, затем слова
    val hl = highlightFor(LessonViewModel.KEY_REVIEW)
    StepTitle("🔁 Повторим прошлый урок")
    Text(step.prev.title, style = MaterialTheme.typography.titleMedium, color = Color.Gray)
    Spacer(Modifier.height(16.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        step.phonics.forEachIndexed { i, p ->
            Chip(p.grapheme, hl == i + 1, color = Color(0xFFFFE3E3), fontSize = 40.sp) { vm.speakPhonic(p) }
        }
    }
    Spacer(Modifier.height(16.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        step.words.forEachIndexed { i, w ->
            Chip("${w.emoji} ${w.text}".trim(), hl == i + 1 + step.phonics.size, fontSize = 30.sp) {
                vm.speakWord(w.text)
            }
        }
    }
}

@Composable
private fun NewSoundStep(step: LessonStep.NewSound, vm: LessonViewModel) {
    val p = step.phonic
    // Сегменты: 0,1 — звук; 2.. — примеры
    val hl = highlightFor(LessonViewModel.keyPhonic(p))
    StepTitle("🆕 Новый звук")
    Spacer(Modifier.height(8.dp))
    val bg by animateColorAsState(if (hl == 0 || hl == 1) HighlightBg else Color.White, label = "g")
    Box(
        Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(bg)
            .border(4.dp, GraphemeColor, RoundedCornerShape(32.dp))
            .clickable { vm.speakPhonic(p) }
            .padding(horizontal = 36.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(p.grapheme.replace("_", "–"), style = MaterialTheme.typography.displayLarge, color = GraphemeColor)
    }
    Spacer(Modifier.height(8.dp))
    if (p.emoji.isNotBlank()) Text(p.emoji, fontSize = 48.sp)
    if (p.hint.isNotBlank()) {
        Text(p.hint, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, color = Ink)
    }
    Spacer(Modifier.height(16.dp))
    if (step.examples.isNotEmpty()) {
        step.examples.forEachIndexed { i, w ->
            Row(
                Modifier
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .clickable { vm.speakWord(w.text) }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(w.emoji, fontSize = 34.sp)
                Spacer(Modifier.size(10.dp))
                // Всё слово подсвечено, когда звучит этот пример; буквы нового звука — красные
                WordView(w, if (hl == i + 2) w.parts.size else null, 40.sp, setOf(p.id))
            }
        }
    } else {
        // Своих слов с этим звуком в уроке нет — показываем примеры из описания фоникса
        p.examples.forEachIndexed { i, ex ->
            Chip(ex, hl == i + 2, fontSize = 34.sp) { vm.speakWord(ex) }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordsStep(
    title: String,
    hint: String,
    words: List<ru.justfishka.chitaika.data.Word>,
    selected: Int,
    vm: LessonViewModel,
    accent: Set<String>
) {
    val w = words.getOrNull(selected) ?: return
    val hl = highlightFor(LessonViewModel.keyBlend(w))
    StepTitle(title)
    Text(hint, style = MaterialTheme.typography.bodyLarge, color = Color.Gray, textAlign = TextAlign.Center)
    Spacer(Modifier.height(12.dp))
    // Крупное слово: части подсвечиваются по мере произношения, в конце — всё слово
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
            .clickable { vm.selectWord(selected) }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (w.emoji.isNotBlank()) Text(w.emoji, fontSize = 64.sp)
        WordView(w, hl, 64.sp, accent)
        if (w.ru.isNotBlank()) Text(w.ru, style = MaterialTheme.typography.titleMedium, color = Color.Gray)
    }
    Spacer(Modifier.height(16.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        words.forEachIndexed { i, word ->
            Chip(
                word.text,
                highlighted = false,
                color = if (i == selected) Color(0xFFD7E9FF) else Color.White,
                fontSize = 26.sp
            ) { vm.selectWord(i) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskStep(step: LessonStep.Task, state: LessonUiState, course: Course, vm: LessonViewModel) {
    val t: LessonTask = step.task
    StepTitle("🎯 Задание ${step.number} из ${step.total}")
    Text(
        when (t.type) {
            TaskType.LISTEN_PICK_PICTURE -> "Послушай и найди картинку"
            TaskType.READ_PICK_PICTURE -> "Прочитай слово и найди картинку"
            TaskType.LISTEN_PICK_WORD -> "Послушай и найди слово"
            TaskType.PICK_SOUND -> "Какие буквы так звучат?"
        },
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(16.dp))

    when (t.type) {
        // Слово показано, звука нет — ребёнок читает сам
        TaskType.READ_PICK_PICTURE -> Text(t.target, style = MaterialTheme.typography.displayMedium, color = Brand)
        // Большая кнопка-динамик для повторного прослушивания
        else -> Box(
            Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(48.dp))
                .background(Sky)
                .clickable { vm.speakCurrent() },
            contentAlignment = Alignment.Center
        ) { Text("🔊", fontSize = 48.sp) }
    }
    Spacer(Modifier.height(20.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        t.options.forEach { opt ->
            val isCorrectShown = state.solved && opt == t.answer
            val isWrong = opt in state.wrong
            val bg by animateColorAsState(
                when {
                    isCorrectShown -> Mint
                    isWrong -> Coral.copy(alpha = 0.35f)
                    else -> Color.White
                }, label = "opt"
            )
            val label = when (t.type) {
                TaskType.LISTEN_PICK_PICTURE, TaskType.READ_PICK_PICTURE ->
                    course.emojiOf(opt).ifBlank { opt }
                TaskType.LISTEN_PICK_WORD -> opt
                TaskType.PICK_SOUND -> course.phonics[opt]?.grapheme?.replace("_", "–") ?: opt
            }
            val big = t.type == TaskType.LISTEN_PICK_PICTURE || t.type == TaskType.READ_PICK_PICTURE
            Box(
                Modifier
                    .size(width = if (big) 104.dp else 140.dp, height = 104.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(bg)
                    .border(3.dp, if (isWrong) Coral else Color(0xFFE0DCEF), RoundedCornerShape(24.dp))
                    .clickable { vm.answer(opt) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontSize = if (big) 56.sp else 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    if (state.solved) {
        Text("✅ Молодец! Жми «Дальше»", style = MaterialTheme.typography.titleLarge, color = Mint)
    } else if (state.wrong.isNotEmpty()) {
        Text("Почти! Попробуй ещё 🙂", style = MaterialTheme.typography.titleLarge, color = Coral)
    }
}

@Composable
private fun StoryStep(step: LessonStep.StoryStep, vm: LessonViewModel) {
    val story = step.story
    val storyHl = highlightFor(LessonViewModel.keyStory(story))
    StepTitle("📖 Читаем историю")
    Text("${story.emoji} ${story.title}", style = MaterialTheme.typography.headlineSmall, color = Brand)
    Spacer(Modifier.height(12.dp))
    story.sentences.forEachIndexed { i, s ->
        val wordHl = highlightFor(LessonViewModel.keySentence(story, i))
        SentenceView(
            sentence = s,
            wordHighlight = wordHl,
            sentenceHighlighted = storyHl == i,
            showRu = true,
            onWordTap = { w -> vm.speakWord(s.says[w]) },
            onSentenceTap = { vm.speakSentenceWords(story, i) }
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun FinishStep(stars: Int, hasNext: Boolean, onNext: () -> Unit, onMap: () -> Unit, onRestart: () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Text("🎉", fontSize = 96.sp)
    Text("Урок пройден!", style = MaterialTheme.typography.displaySmall, color = Brand, textAlign = TextAlign.Center)
    Spacer(Modifier.height(12.dp))
    Stars(stars, 54.sp)
    Spacer(Modifier.height(32.dp))
    if (hasNext) {
        BigButton("Следующий урок", "🚀", Mint, Modifier.fillMaxWidth(), onClick = onNext)
        Spacer(Modifier.height(12.dp))
    }
    BigButton("К карте уроков", "🗺️", Brand, Modifier.fillMaxWidth(), onClick = onMap)
    Spacer(Modifier.height(12.dp))
    BigButton("Пройти ещё раз", "🔁", Color(0xFF9E9EB8), Modifier.fillMaxWidth(), onClick = onRestart)
}

@Composable
private fun StepTitle(text: String) {
    Text(text, style = MaterialTheme.typography.headlineMedium, color = Ink, textAlign = TextAlign.Center)
}
