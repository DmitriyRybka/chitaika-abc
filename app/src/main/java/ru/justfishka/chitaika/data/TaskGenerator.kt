package ru.justfishka.chitaika.data

import kotlin.random.Random

/**
 * Автоматически придумывает задания для урока, если в JSON их нет
 * (удобно для своих уроков: достаточно указать слова с эмодзи).
 * Генерация детерминированная (seed от id урока) — варианты не «прыгают» между запусками.
 */
object TaskGenerator {

    fun generate(lesson: Lesson, allWords: List<Word>, phonics: Map<String, Phonic>): List<LessonTask> {
        val rnd = Random(lesson.id.hashCode())
        val tasks = ArrayList<LessonTask>()

        val pictured = lesson.words.filter { it.emoji.isNotBlank() }
        // Отвлекающие картинки: другие слова с эмодзи, у которых эмодзи отличается
        val picturePool = (pictured + allWords.filter { it.emoji.isNotBlank() })
            .distinctBy { it.emoji }

        fun pictureOptions(target: Word): List<String> {
            val others = picturePool.filter { it.text != target.text && it.emoji != target.emoji }
                .shuffled(rnd).take(2).map { it.text }
            return (others + target.text).shuffled(rnd)
        }

        // 1–2: услышать слово → выбрать картинку
        pictured.shuffled(rnd).take(2).forEach { w ->
            tasks += LessonTask(TaskType.LISTEN_PICK_PICTURE, w.text, pictureOptions(w), w.text)
        }
        // 3–4: прочитать слово → выбрать картинку
        pictured.shuffled(rnd).take(2).forEach { w ->
            tasks += LessonTask(TaskType.READ_PICK_PICTURE, w.text, pictureOptions(w), w.text)
        }
        // 5: услышать слово → выбрать написание (варианты — похожие по длине слова урока)
        lesson.words.shuffled(rnd).firstOrNull()?.let { w ->
            val others = (lesson.words + allWords).map { it.text }.distinct()
                .filter { it != w.text }
                .sortedBy { kotlin.math.abs(it.length - w.text.length) }
                .take(6).shuffled(rnd).take(2)
            if (others.size == 2) {
                tasks += LessonTask(TaskType.LISTEN_PICK_WORD, w.text, (others + w.text).shuffled(rnd), w.text)
            }
        }
        // 6: услышать звук → выбрать буквы
        lesson.phonicIds.filter { it in phonics }.shuffled(rnd).firstOrNull()?.let { pid ->
            val target = phonics.getValue(pid)
            val others = phonics.values.filter { it.id != pid && it.grapheme != target.grapheme }
                .shuffled(rnd).take(2).map { it.id }
            tasks += LessonTask(TaskType.PICK_SOUND, pid, (others + pid).shuffled(rnd), pid)
        }
        return tasks
    }
}
