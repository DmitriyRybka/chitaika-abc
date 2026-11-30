package ru.justfishka.chitaika.ui.lesson

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.justfishka.chitaika.ChitaikaApp
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.data.Lang
import ru.justfishka.chitaika.data.Lesson
import ru.justfishka.chitaika.data.LessonTask
import ru.justfishka.chitaika.data.Phonic
import ru.justfishka.chitaika.data.Segment
import ru.justfishka.chitaika.data.Story
import ru.justfishka.chitaika.data.TaskType
import ru.justfishka.chitaika.data.Word
import ru.justfishka.chitaika.tts.SpeechScripts

/** Шаги урока в порядке прохождения. */
sealed interface LessonStep {
    /** Повторение предыдущего урока (каждый урок начинается с него). */
    data class Review(val prev: Lesson, val phonics: List<Phonic>, val words: List<Word>) : LessonStep
    /** Новый звук: «слышу звук → вижу буквы → повторяю». */
    data class NewSound(val phonic: Phonic, val examples: List<Word>) : LessonStep
    /** Чтение слов по звукам (blending). */
    data class Blending(val words: List<Word>) : LessonStep
    /** Слова-исключения — запоминаем целиком. */
    data class SightWords(val words: List<Word>) : LessonStep
    /** Игровое задание с мгновенной проверкой. */
    data class Task(val task: LessonTask, val number: Int, val total: Int) : LessonStep
    /** Мини-история на изученных звуках. */
    data class StoryStep(val story: Story) : LessonStep
    /** Итог урока. */
    data class Finish(val stars: Int) : LessonStep
}

/** Состояние экрана урока. */
data class LessonUiState(
    val lesson: Lesson? = null,
    val steps: List<LessonStep> = emptyList(),
    val index: Int = 0,
    val mistakes: Int = 0,
    /** Задание решено верно — можно идти дальше. */
    val solved: Boolean = false,
    /** Неверно выбранные варианты текущего задания (подсвечиваются красным). */
    val wrong: Set<String> = emptySet(),
    /** Выбранное слово на шаге чтения/sight words. */
    val selectedWord: Int = 0,
    val nextLessonId: String? = null
) {
    val step: LessonStep? get() = steps.getOrNull(index)
    val canGoNext: Boolean get() = step !is LessonStep.Task || solved
}

/**
 * Логика урока (MVVM): строит шаги из JSON-урока, ведёт по ним, проверяет ответы,
 * сохраняет прогресс и запускает озвучку.
 */
class LessonViewModel(application: Application, private val lessonId: String) : AndroidViewModel(application) {

    private val app = application as ChitaikaApp
    private val tts = app.tts
    private val course: Course? = app.content.course.value

    private val _state = MutableStateFlow(LessonUiState())
    val state: StateFlow<LessonUiState> = _state.asStateFlow()

    init {
        val c = course
        val lesson = c?.lesson(lessonId)
        if (c != null && lesson != null) {
            val i = c.lessons.indexOfFirst { it.id == lessonId }
            _state.value = LessonUiState(
                lesson = lesson,
                steps = buildSteps(c, lesson),
                nextLessonId = c.lessons.getOrNull(i + 1)?.id
            )
            speakCurrent()
        }
    }

    /** Курс для экрана (словарь эмодзи, фониксы). */
    fun course(): Course? = course

    private fun buildSteps(c: Course, lesson: Lesson): List<LessonStep> {
        val steps = ArrayList<LessonStep>()

        // 1. Повторение предыдущего урока
        c.reviewFor(lesson)?.let { prev ->
            val ph = prev.phonicIds.mapNotNull { c.phonics[it] }
            val words = (prev.words.take(4) + prev.sightWords.take(2))
            if (ph.isNotEmpty() || words.isNotEmpty()) steps += LessonStep.Review(prev, ph, words)
        }
        // 2. Новые звуки по одному
        lesson.phonicIds.mapNotNull { c.phonics[it] }.forEach { p ->
            val examples = lesson.words.filter { w -> w.parts.any { it.phonicId == p.id } }.take(4)
            steps += LessonStep.NewSound(p, examples)
        }
        // 3. Чтение слов по звукам
        if (lesson.words.isNotEmpty()) steps += LessonStep.Blending(lesson.words)
        // 4. Слова-исключения
        if (lesson.sightWords.isNotEmpty()) steps += LessonStep.SightWords(lesson.sightWords)
        // 5. Задания
        lesson.tasks.forEachIndexed { i, t -> steps += LessonStep.Task(t, i + 1, lesson.tasks.size) }
        // 6. Мини-история
        lesson.story?.takeIf { it.sentences.isNotEmpty() }?.let { steps += LessonStep.StoryStep(it) }
        // 7. Финиш (звёзды вычисляются при входе)
        steps += LessonStep.Finish(0)
        return steps
    }

    // ---------------- навигация по шагам ----------------

    fun next() {
        val s = _state.value
        if (!s.canGoNext || s.index >= s.steps.lastIndex) return
        var newIndex = s.index + 1
        var steps = s.steps
        if (steps[newIndex] is LessonStep.Finish) {
            // Урок завершён: звёзды по числу ошибок, сохраняем прогресс
            val stars = when {
                s.mistakes == 0 -> 3
                s.mistakes <= 2 -> 2
                else -> 1
            }
            app.progress.complete(lessonId, stars)
            steps = steps.toMutableList().also { it[newIndex] = LessonStep.Finish(stars) }
        }
        _state.value = s.copy(steps = steps, index = newIndex, solved = false, wrong = emptySet(), selectedWord = 0)
        speakCurrent()
    }

    fun prev() {
        val s = _state.value
        if (s.index == 0) return
        // В задания назад не возвращаемся — они уже решены; просто шаг назад
        _state.value = s.copy(index = s.index - 1, solved = true, wrong = emptySet(), selectedWord = 0)
        speakCurrent()
    }

    /** Начать урок заново (кнопка на финише). */
    fun restart() {
        _state.update { it.copy(index = 0, mistakes = 0, solved = false, wrong = emptySet(), selectedWord = 0) }
        speakCurrent()
    }

    // ---------------- задания ----------------

    /** Ответ на задание: мгновенная проверка + озвученная реакция. */
    fun answer(option: String) {
        val s = _state.value
        val step = s.step as? LessonStep.Task ?: return
        if (s.solved) return
        if (option == step.task.answer) {
            _state.value = s.copy(solved = true)
            tts.speak("feedback", SpeechScripts.ru(PRAISE.random()))
        } else if (option !in s.wrong) {
            _state.value = s.copy(mistakes = s.mistakes + 1, wrong = s.wrong + option)
            tts.speak("feedback", SpeechScripts.ru("Попробуй ещё раз"))
        }
    }

    // ---------------- озвучка ----------------

    fun selectWord(i: Int) {
        _state.update { it.copy(selectedWord = i) }
        speakCurrent()
    }

    /** Кнопка «Слушать»: озвучить содержимое текущего шага. */
    fun speakCurrent() {
        val s = _state.value
        val c = course ?: return
        when (val step = s.step) {
            is LessonStep.Review -> tts.speak(
                KEY_REVIEW,
                listOf(Segment("Повторим", Lang.RU, 400L)) +
                    step.phonics.map { Segment(it.say, pauseAfterMs = 450L) } +
                    step.words.map { Segment(it.text, pauseAfterMs = 450L) }
            )
            is LessonStep.NewSound -> tts.speak(
                keyPhonic(step.phonic),
                SpeechScripts.phonic(step.phonic, step.examples.map { it.text }.ifEmpty { step.phonic.examples })
            )
            is LessonStep.Blending -> step.words.getOrNull(s.selectedWord)?.let { w ->
                tts.speak(keyBlend(w), SpeechScripts.blend(c, w))
            }
            is LessonStep.SightWords -> step.words.getOrNull(s.selectedWord)?.let { w ->
                // Sight word: целиком, дважды
                tts.speak(keyBlend(w), listOf(Segment(w.text, pauseAfterMs = 600L), Segment(w.text)))
            }
            is LessonStep.Task -> speakTask(c, step.task)
            is LessonStep.StoryStep -> tts.speak(keyStory(step.story), SpeechScripts.storyBySentences(step.story))
            is LessonStep.Finish -> tts.speak("finish", SpeechScripts.ru("Урок пройден! Молодец!"))
            null -> Unit
        }
    }

    private fun speakTask(c: Course, t: LessonTask) {
        when (t.type) {
            TaskType.LISTEN_PICK_PICTURE ->
                tts.speak(KEY_TASK, SpeechScripts.ruThenEn("Послушай и найди картинку", t.target))
            TaskType.READ_PICK_PICTURE ->
                tts.speak(KEY_TASK, SpeechScripts.ru("Прочитай слово и найди картинку"))
            TaskType.LISTEN_PICK_WORD ->
                tts.speak(KEY_TASK, SpeechScripts.ruThenEn("Послушай и найди слово", t.target))
            TaskType.PICK_SOUND -> {
                val p = c.phonics[t.target]
                val sound = p?.let { SpeechScripts.phonicSound(it) } ?: listOf(Segment(t.target))
                tts.speak(KEY_TASK, listOf(Segment("Какие буквы так звучат?", Lang.RU, 400L)) + sound)
            }
        }
    }

    /** Озвучить одно слово (нажатие на слово/картинку). */
    fun speakWord(text: String) = tts.speakEn("word:$text", text)

    /** Озвучить фоникс (нажатие на фишку звука). */
    fun speakPhonic(p: Phonic) = tts.speak(keyPhonic(p), listOf(Segment(p.say)))

    /** Озвучить предложение истории по словам. */
    fun speakSentenceWords(story: Story, i: Int) {
        val sentence = story.sentences.getOrNull(i) ?: return
        tts.speak(keySentence(story, i), SpeechScripts.sentenceByWords(sentence))
    }

    override fun onCleared() {
        tts.stop()
        super.onCleared()
    }

    companion object {
        const val KEY_REVIEW = "review"
        const val KEY_TASK = "task"
        fun keyPhonic(p: Phonic) = "phonic:${p.id}"
        fun keyBlend(w: Word) = "blend:${w.text}"
        fun keyStory(s: Story) = "story:${s.id}"
        fun keySentence(s: Story, i: Int) = "sent:${s.id}:$i"

        private val PRAISE = listOf("Молодец!", "Правильно!", "Отлично!", "Супер!", "Верно!")
    }
}
