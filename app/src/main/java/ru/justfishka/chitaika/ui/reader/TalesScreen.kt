package ru.justfishka.chitaika.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.tts.SpeechScripts
import ru.justfishka.chitaika.ui.components.KeepScreenOn
import ru.justfishka.chitaika.ui.components.ListenRepeatBar
import ru.justfishka.chitaika.ui.components.SentenceView
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.components.highlightFor
import ru.justfishka.chitaika.ui.components.rememberTts
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Ink

/** Список адаптированных сказок (финал курса). */
@Composable
fun TalesScreen(course: Course, onBack: () -> Unit, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Сказки", onBack)
        Text(
            "Сказки лучше читать после 5-го модуля — в них встречаются все изученные звуки.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(16.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(course.tales, key = { it.id }) { tale ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .clickable { onOpen(tale.id) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tale.emoji, fontSize = 48.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(tale.title, style = MaterialTheme.typography.titleLarge, color = Brand)
                        Text(tale.titleRu, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                        Text("${tale.sentences.size} предложений", style = MaterialTheme.typography.bodyMedium, color = Ink)
                    }
                }
            }
        }
    }
}

/**
 * Чтение сказки: «Слушать» — читает по предложениям с подсветкой,
 * ▶ у предложения — по словам, нажатие на слово — одно слово.
 */
@Composable
fun TaleReaderScreen(course: Course, taleId: String, onBack: () -> Unit) {
    val tts = rememberTts()
    val tale = course.tales.firstOrNull { it.id == taleId }
    var showRu by rememberSaveable { mutableStateOf(false) }
    KeepScreenOn()

    Column(Modifier.fillMaxSize()) {
        TopBar(tale?.title ?: "Сказка", onBack)
        if (tale == null) {
            Text("Сказка не найдена", Modifier.padding(20.dp))
            return@Column
        }
        val storyKey = "tale:${tale.id}"
        val storyHl = highlightFor(storyKey)

        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${tale.emoji} ${tale.titleRu}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("перевод ", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showRu, onCheckedChange = { showRu = it })
        }
        ListenRepeatBar(
            onListen = { tts.speak(storyKey, SpeechScripts.storyBySentences(tale)) },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(tale.sentences) { i, s ->
                val sentKey = "tale:${tale.id}:$i"
                SentenceView(
                    sentence = s,
                    wordHighlight = highlightFor(sentKey),
                    sentenceHighlighted = storyHl == i,
                    showRu = showRu,
                    onWordTap = { w -> tts.speakEn("word:${s.says[w]}", s.says[w]) },
                    onSentenceTap = { tts.speak(sentKey, SpeechScripts.sentenceByWords(s)) }
                )
            }
        }
    }
}
