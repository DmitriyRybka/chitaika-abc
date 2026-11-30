package ru.justfishka.chitaika.ui.lessons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.ui.MainViewModel
import ru.justfishka.chitaika.ui.components.Stars
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.theme.Ink
import ru.justfishka.chitaika.ui.theme.ModuleColors

/**
 * Карта уроков: модули — заголовки, уроки — плитки.
 * ✅ + звёзды — пройден (можно перепройти), 🔒 — ещё закрыт (сначала пройди предыдущий).
 */
@Composable
fun LessonMapScreen(
    course: Course,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val stars by vm.stars.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        val done = course.lessons.count { (stars[it.id] ?: 0) > 0 }
        TopBar("Уроки  $done / ${course.lessons.size}", onBack)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            course.modules.forEach { module ->
                val lessons = course.lessonsOf(module.number)
                if (lessons.isEmpty()) return@forEach
                val color = ModuleColors[(module.number - 1).mod(ModuleColors.size)]

                // Заголовок модуля на всю ширину
                item(span = { GridItemSpan(maxLineSpan) }, key = "m${module.number}") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(module.emoji, fontSize = 28.sp)
                        Text(
                            "  ${module.number}. ${module.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink
                        )
                    }
                }

                items(lessons, key = { it.id }) { lesson ->
                    val s = stars[lesson.id] ?: 0
                    val unlocked = vm.isUnlocked(course, lesson, stars)
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (s > 0) color else color.copy(alpha = 0.55f))
                            .clickable(enabled = unlocked) { onOpenLesson(lesson.id) }
                            .alpha(if (unlocked) 1f else 0.45f)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                when {
                                    s > 0 -> "✅"
                                    unlocked -> "▶️"
                                    else -> "🔒"
                                },
                                fontSize = 18.sp
                            )
                            Text(
                                "${course.lessons.indexOf(lesson) + 1}",
                                fontSize = 30.sp,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                lesson.title,
                                fontSize = 13.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Box(Modifier.size(width = 80.dp, height = 22.dp), contentAlignment = Alignment.Center) {
                                if (s > 0) Stars(s, 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
