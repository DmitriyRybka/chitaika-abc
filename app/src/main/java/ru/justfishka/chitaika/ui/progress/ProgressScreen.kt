package ru.justfishka.chitaika.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.ui.MainViewModel
import ru.justfishka.chitaika.ui.components.Chip
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.components.rememberTts
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Coral
import ru.justfishka.chitaika.ui.theme.Mint
import ru.justfishka.chitaika.ui.theme.Sky
import ru.justfishka.chitaika.ui.theme.Sunny

/** «Мои успехи»: пройденные уроки, звёзды, изученные звуки и слова. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(course: Course, vm: MainViewModel, onBack: () -> Unit) {
    val stars by vm.stars.collectAsStateWithLifecycle()
    val tts = rememberTts()

    val doneLessons = course.lessons.filter { (stars[it.id] ?: 0) > 0 }
    val learnedPhonics = doneLessons.flatMap { it.phonicIds }.distinct().mapNotNull { course.phonics[it] }
    val learnedWords = doneLessons.flatMap { it.words }.distinctBy { it.text.lowercase() }
    val learnedSight = doneLessons.flatMap { it.sightWords }.distinctBy { it.text.lowercase() }
    val totalStars = stars.values.sum()

    Column(Modifier.fillMaxSize()) {
        TopBar("Мои успехи", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("📚", "${doneLessons.size}/${course.lessons.size}", "уроков", Coral, Modifier.weight(1f))
                StatCard("⭐", "$totalStars", "звёзд", Sunny, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("🔊", "${learnedPhonics.size}", "звуков", Sky, Modifier.weight(1f))
                StatCard("🔤", "${learnedWords.size + learnedSight.size}", "слов", Mint, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { doneLessons.size.toFloat() / course.lessons.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                color = Mint
            )

            // По модулям
            Spacer(Modifier.height(20.dp))
            Text("Модули", style = MaterialTheme.typography.headlineSmall)
            course.modules.forEach { m ->
                val ls = course.lessonsOf(m.number)
                if (ls.isNotEmpty()) {
                    val d = ls.count { (stars[it.id] ?: 0) > 0 }
                    Text(
                        "${m.emoji} ${m.title}: $d из ${ls.size}" + if (d == ls.size) "  ✅" else "",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Изученные звуки (нажми — послушай)", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            if (learnedPhonics.isEmpty()) {
                Text("Пока пусто — пройди первый урок! 🙂", color = Color.Gray)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                learnedPhonics.forEach { p ->
                    Chip(p.grapheme.replace("_", "–"), false, fontSize = 22.sp) {
                        tts.speakEn("phonic:${p.id}", p.say)
                    }
                }
            }

            if (learnedSight.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("Слова-запоминалки", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    learnedSight.forEach { w ->
                        Chip(w.text, false, fontSize = 20.sp) { tts.speakEn("word:${w.text}", w.text) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(color)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 30.sp)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}
