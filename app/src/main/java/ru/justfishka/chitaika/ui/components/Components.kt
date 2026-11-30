package ru.justfishka.chitaika.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.justfishka.chitaika.ChitaikaApp
import ru.justfishka.chitaika.data.Sentence
import ru.justfishka.chitaika.data.Word
import ru.justfishka.chitaika.tts.TtsManager
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.GraphemeColor
import ru.justfishka.chitaika.ui.theme.HighlightBg
import ru.justfishka.chitaika.ui.theme.Ink
import ru.justfishka.chitaika.ui.theme.Mint

/** Доступ к общему TtsManager из любого экрана. */
@Composable
fun rememberTts(): TtsManager = (LocalContext.current.applicationContext as ChitaikaApp).tts

/** Индекс подсвеченного сегмента для очереди с меткой [key] (или null). */
@Composable
fun highlightFor(key: String): Int? {
    val hl by rememberTts().highlight.collectAsStateWithLifecycle()
    return hl?.takeIf { it.key == key }?.index
}

/** Пока этот элемент на экране — экран не гаснет (keep screen on). */
@Composable
fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

/** Верхняя панель: кнопка «назад» + заголовок. */
@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Brand)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text("⬅", fontSize = 28.sp, color = Color.White)
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        trailing()
    }
}

/** Большая яркая кнопка с эмодзи — под детский палец. */
@Composable
fun BigButton(
    text: String,
    emoji: String,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 64.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text(emoji, fontSize = 26.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Пара главных кнопок урока: «Слушать» и «Повторить». */
@Composable
fun ListenRepeatBar(onListen: () -> Unit, modifier: Modifier = Modifier) {
    val tts = rememberTts()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BigButton("Слушать", "🔊", Brand, Modifier.weight(1f), onClick = onListen)
        // «Повторить» мгновенно прерывает текущую озвучку и запускает её заново
        BigButton("Повторить", "🔁", Color(0xFFF59E0B), Modifier.weight(1f)) {
            tts.repeat()
        }
    }
}

/**
 * Слово, разбитое на части (s-a-t). Буквы-звуки выделены цветом,
 * часть [highlight] подсвечена фоном; highlight == parts.size — подсвечено всё слово.
 */
@Composable
fun WordView(
    word: Word,
    highlight: Int?,
    fontSize: TextUnit = 56.sp,
    accentPhonics: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val whole = highlight != null && highlight >= word.parts.size
    val text = buildAnnotatedString {
        word.parts.forEachIndexed { i, p ->
            val isHl = whole || highlight == i
            val isAccent = p.phonicId != null && p.phonicId in accentPhonics
            withStyle(
                SpanStyle(
                    background = if (isHl) HighlightBg else Color.Transparent,
                    color = when {
                        p.silent -> Color.Gray.copy(alpha = 0.6f)
                        isAccent -> GraphemeColor
                        else -> Ink
                    },
                    fontWeight = if (isAccent) FontWeight.ExtraBold else FontWeight.Bold
                )
            ) { append(p.text) }
        }
    }
    Text(text, fontSize = fontSize, modifier = modifier, textAlign = TextAlign.Center)
}

/** Звёзды за урок. */
@Composable
fun Stars(count: Int, size: TextUnit = 18.sp) {
    Text("⭐".repeat(count.coerceIn(0, 3)) + "☆".repeat(3 - count.coerceIn(0, 3)), fontSize = size)
}

/** Карточка-«фишка» (звук или слово) с подсветкой. */
@Composable
fun Chip(
    text: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: TextUnit = 24.sp,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (highlighted) HighlightBg else color, label = "chip")
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = fontSize, fontWeight = FontWeight.Bold, color = Ink)
    }
}

/**
 * Предложение со словами-сегментами. Нажатие на слово — озвучить его.
 * @param wordHighlight индекс звучащего слова
 * @param sentenceHighlighted подсветить всё предложение (чтение целиком)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceView(
    sentence: Sentence,
    wordHighlight: Int?,
    sentenceHighlighted: Boolean,
    showRu: Boolean,
    onWordTap: (Int) -> Unit,
    onSentenceTap: () -> Unit
) {
    val bg by animateColorAsState(
        if (sentenceHighlighted) HighlightBg.copy(alpha = 0.55f) else Color.White, label = "sent"
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FlowRow(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sentence.tokens.forEachIndexed { i, token ->
                    Chip(
                        text = token,
                        highlighted = wordHighlight == i,
                        color = Color.Transparent,
                        fontSize = 26.sp
                    ) { onWordTap(i) }
                }
            }
            // Кнопка «прочитать по словам»
            TextButton(onClick = onSentenceTap) { Text("▶", fontSize = 26.sp, color = Mint) }
        }
        if (showRu && sentence.ru.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(sentence.ru, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
}
