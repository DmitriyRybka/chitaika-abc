package ru.justfishka.chitaika.ui.alphabet

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.components.highlightFor
import ru.justfishka.chitaika.ui.components.rememberTts
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Coral
import ru.justfishka.chitaika.ui.theme.HighlightBg
import ru.justfishka.chitaika.ui.theme.Ink
import ru.justfishka.chitaika.ui.theme.ModuleColors

/**
 * Алфавит: сверху крупная карточка выбранной буквы (название → звук → слово),
 * снизу сетка из 26 букв. Нажатие на букву — выбрать и озвучить.
 */
@Composable
fun AlphabetScreen(course: Course, onBack: () -> Unit) {
    val tts = rememberTts()
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val letters = course.alphabet
    KeepScreenOn()

    Column(Modifier.fillMaxSize()) {
        TopBar("Алфавит", onBack)
        val card = letters.getOrNull(selected)
        if (card == null) {
            Text("Алфавит не загружен", Modifier.padding(20.dp))
            return@Column
        }
        val key = "letter:${card.letter}"
        val hl = highlightFor(key)
        fun play() = tts.speak(key, SpeechScripts.letter(card))

        // Карточка буквы: сегмент 0 — название, 1 — звук (подсвечиваем букву), 2 — слово
        val letterBg by animateColorAsState(if (hl == 0 || hl == 1) HighlightBg else Color.White, label = "l")
        val wordBg by animateColorAsState(if (hl == 2) HighlightBg else Color.White, label = "w")
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(letterBg)
                    .clickable { play() }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${card.letter.uppercase()}${card.letter.lowercase()}",
                    style = MaterialTheme.typography.displayLarge,
                    color = Coral
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(wordBg)
                    .clickable { tts.speakEn("word:${card.word}", card.word) }
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(card.emoji, fontSize = 52.sp)
                Text(card.word, style = MaterialTheme.typography.headlineMedium, color = Brand)
                Text(card.ru, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            }
        }
        ListenRepeatBar(onListen = { play() }, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 64.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(letters, key = { _, card -> card.letter }) { i, l ->
                val color = ModuleColors[i % ModuleColors.size]
                Box(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (i == selected) Ink else color)
                        .clickable {
                            selected = i
                            tts.speak("letter:${l.letter}", SpeechScripts.letter(l))
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(l.letter.uppercase(), fontSize = 30.sp, color = Color.White)
                        Spacer(Modifier.width(2.dp))
                        Text(l.letter.lowercase(), fontSize = 22.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
