package ru.justfishka.chitaika.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.justfishka.chitaika.ui.Screen
import ru.justfishka.chitaika.ui.components.rememberTts
import ru.justfishka.chitaika.data.Lang
import ru.justfishka.chitaika.data.Segment
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Coral
import ru.justfishka.chitaika.ui.theme.Mint
import ru.justfishka.chitaika.ui.theme.Sky
import ru.justfishka.chitaika.ui.theme.Sunny

/** Главное меню: крупные плитки с эмодзи — понятны ребёнку без чтения. */
@Composable
fun HomeScreen(onOpen: (Screen) -> Unit) {
    val tts = rememberTts()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Text("🐟📖", fontSize = 56.sp)
        Text(
            "Читайка ABC",
            style = MaterialTheme.typography.displaySmall,
            color = Brand,
            textAlign = TextAlign.Center
        )
        Text(
            "Учимся читать по-английски",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray
        )
        Spacer(Modifier.height(24.dp))

        // Каждая плитка при нажатии ещё и проговаривает своё название по-русски
        fun go(screen: Screen, title: String) {
            onOpen(screen)
            tts.speak("menu", listOf(Segment(title, Lang.RU)))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("🔤", "Алфавит", Sky, Modifier.weight(1f)) { go(Screen.Alphabet, "Алфавит") }
            Tile("🗺️", "Уроки", Coral, Modifier.weight(1f)) { go(Screen.LessonMap, "Уроки") }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("🧚", "Сказки", Mint, Modifier.weight(1f)) { go(Screen.Tales, "Сказки") }
            Tile("🏆", "Прогресс", Sunny, Modifier.weight(1f)) { go(Screen.Progress, "Мои успехи") }
        }
        Spacer(Modifier.height(24.dp))
        Tile("⚙️", "Настройки", Color(0xFF9E9EB8), Modifier.fillMaxWidth(), small = true) {
            onOpen(Screen.Settings)
        }
    }
}

@Composable
private fun Tile(
    emoji: String,
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(vertical = if (small) 14.dp else 26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = if (small) 28.sp else 54.sp)
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}
