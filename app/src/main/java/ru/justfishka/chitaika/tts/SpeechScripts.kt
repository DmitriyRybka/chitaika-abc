package ru.justfishka.chitaika.tts

import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.data.Lang
import ru.justfishka.chitaika.data.LetterCard
import ru.justfishka.chitaika.data.Phonic
import ru.justfishka.chitaika.data.Segment
import ru.justfishka.chitaika.data.Sentence
import ru.justfishka.chitaika.data.Story
import ru.justfishka.chitaika.data.Word

/**
 * «Сценарии» озвучки: превращают элементы контента в списки сегментов.
 * Номер сегмента = номер подсвечиваемого элемента на экране (это контракт с UI).
 */
object SpeechScripts {

    /** Как произнести часть слова: звук фоникса, если он известен, иначе сами буквы. */
    private fun partSay(course: Course, phonicId: String?, text: String): String =
        phonicId?.let { course.phonics[it]?.say } ?: text

    /**
     * «Склеивание» слова: s… a… t… → sat.
     * Сегменты 0..n-1 — части слова, сегмент n — слово целиком (UI подсвечивает всё слово).
     */
    fun blend(course: Course, word: Word): List<Segment> {
        val parts = word.parts.map { p ->
            Segment(
                say = if (p.silent) "" else partSay(course, p.phonicId, p.text),
                pauseAfterMs = 180L
            )
        }
        return parts + Segment(word.text, pauseAfterMs = 300L)
    }

    /** Слово целиком (один сегмент). */
    fun word(word: Word): List<Segment> = listOf(Segment(word.text))

    /**
     * Карточка фоникса: звук, звук, затем примеры.
     * Сегменты 0 и 1 — графема, 2.. — примеры по порядку.
     */
    fun phonic(p: Phonic, examples: List<String> = p.examples): List<Segment> =
        listOf(Segment(p.say, pauseAfterMs = 400L), Segment(p.say, pauseAfterMs = 500L)) +
            examples.map { Segment(it, pauseAfterMs = 400L) }

    /** Только звук фоникса — для задания «какие буквы дают этот звук». */
    fun phonicSound(p: Phonic): List<Segment> =
        listOf(Segment(p.say, pauseAfterMs = 400L), Segment(p.say), Segment(p.examples.firstOrNull().orEmpty()))

    /** Буква алфавита: сегмент 0 — название, 1 — звук, 2 — слово-пример. */
    fun letter(card: LetterCard): List<Segment> = listOf(
        Segment(card.name, pauseAfterMs = 450L),
        Segment(card.sound, pauseAfterMs = 450L),
        Segment(card.word)
    )

    /** Предложение по словам: сегмент i — слово i (медленное чтение с подсветкой). */
    fun sentenceByWords(s: Sentence): List<Segment> =
        s.says.map { Segment(it, pauseAfterMs = 120L) }

    /** Текст по предложениям: сегмент i — предложение i целиком. */
    fun storyBySentences(story: Story): List<Segment> =
        story.sentences.map { Segment(it.text, pauseAfterMs = 600L) }

    /** Русская фраза интерфейса («Молодец!»). */
    fun ru(text: String): List<Segment> = listOf(Segment(text, Lang.RU))

    /** Русская подсказка + английское слово (для заданий). */
    fun ruThenEn(ru: String, en: String): List<Segment> =
        listOf(Segment(ru, Lang.RU, pauseAfterMs = 350L), Segment(en, Lang.EN))
}
