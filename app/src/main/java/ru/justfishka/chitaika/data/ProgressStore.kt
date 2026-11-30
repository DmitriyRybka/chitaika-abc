package ru.justfishka.chitaika.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Прогресс ребёнка: сколько звёзд получено за каждый урок (0 — не пройден).
 * Хранится в SharedPreferences и сохраняется сразу при изменении.
 */
class ProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    private val _stars = MutableStateFlow(readAll())
    /** id урока → звёзды (1..3). Нет ключа — урок не пройден. */
    val stars: StateFlow<Map<String, Int>> = _stars.asStateFlow()

    private fun readAll(): Map<String, Int> =
        prefs.all.mapNotNull { (k, v) ->
            if (k.startsWith(PREFIX) && v is Int) k.removePrefix(PREFIX) to v else null
        }.toMap()

    /** Отметить урок пройденным. Звёзды сохраняются лучшие из всех попыток. */
    fun complete(lessonId: String, stars: Int) {
        val best = maxOf(stars.coerceIn(1, 3), _stars.value[lessonId] ?: 0)
        prefs.edit().putInt(PREFIX + lessonId, best).apply()
        _stars.value = _stars.value + (lessonId to best)
    }

    fun isDone(lessonId: String): Boolean = (_stars.value[lessonId] ?: 0) > 0

    /** Полный сброс прогресса. */
    fun reset() {
        prefs.edit().clear().apply()
        _stars.value = emptyMap()
    }

    /**
     * Открыт ли урок: модули доступны все сразу,
     * а внутри модуля урок открывается после прохождения предыдущего.
     */
    fun isUnlocked(course: Course, lesson: Lesson, stars: Map<String, Int> = _stars.value): Boolean {
        val inModule = course.lessonsOf(lesson.module)
        val i = inModule.indexOfFirst { it.id == lesson.id }
        if (i <= 0) return true
        return (stars[inModule[i - 1].id] ?: 0) > 0
    }

    private companion object {
        const val PREFIX = "stars_"
    }
}
