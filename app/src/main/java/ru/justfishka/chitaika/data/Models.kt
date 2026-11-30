package ru.justfishka.chitaika.data

/*
 * Модели контента курса. Все они строятся из JSON (см. ContentParser)
 * и неизменяемы — экраны только читают их.
 */

/** Язык, на котором TTS произносит сегмент. */
enum class Lang { EN, RU }

/**
 * Один сегмент озвучки — минимальная единица для синтеза речи и подсветки.
 * @param say что произнести (пустая строка = только подсветить и выдержать паузу)
 * @param lang язык голоса
 * @param pauseAfterMs пауза после сегмента перед следующим
 */
data class Segment(
    val say: String,
    val lang: Lang = Lang.EN,
    val pauseAfterMs: Long = 250L
)

/**
 * Фоникс — правило чтения: буквосочетание (графема) и звук, который оно даёт.
 * @param id уникальный ключ (например "sh", "a_e", "th_voiced")
 * @param grapheme как пишется ("sh", "a_e", "th")
 * @param say строка, которую TTS читает как «звук» (приближение: "sss", "shh", "ay")
 * @param hint подсказка по-русски («как русское Ш»)
 * @param examples примеры слов, в которых звучит этот фоникс
 * @param emoji картинка-ассоциация
 */
data class Phonic(
    val id: String,
    val grapheme: String,
    val say: String,
    val hint: String,
    val examples: List<String>,
    val emoji: String
)

/** Карточка алфавита: буква, её название, звук и короткое слово-пример. */
data class LetterCard(
    val letter: String,
    val name: String,      // как TTS читает название буквы: "bee"
    val sound: String,     // как TTS читает звук буквы: "buh"
    val word: String,      // пример: "bat"
    val emoji: String,
    val ru: String         // перевод слова-примера
)

/**
 * Часть слова для пословного «склеивания» (blending): s-a-t → sat.
 * @param text буквы этой части, как они написаны в слове
 * @param phonicId какой фоникс здесь звучит (null — читать text как есть)
 * @param silent немая буква (например e в cake) — не произносится
 */
data class WordPart(
    val text: String,
    val phonicId: String?,
    val silent: Boolean
)

/**
 * Слово урока.
 * @param sight true — «слово-исключение» (sight word): не читается по правилам, учится целиком
 */
data class Word(
    val text: String,
    val parts: List<WordPart>,
    val emoji: String,
    val ru: String,
    val sight: Boolean
)

/**
 * Предложение текста. Разбивается на словесные сегменты автоматически по пробелам.
 * @param tokens слова для показа (с пунктуацией)
 * @param says то же, но очищено для TTS
 */
data class Sentence(
    val text: String,
    val ru: String,
    val tokens: List<String>,
    val says: List<String>
)

/** История/сказка: заголовок, картинка и список предложений. */
data class Story(
    val id: String,
    val title: String,
    val titleRu: String,
    val emoji: String,
    val sentences: List<Sentence>
)

/** Типы игровых заданий. */
enum class TaskType(val json: String) {
    /** Услышать слово → выбрать картинку */
    LISTEN_PICK_PICTURE("listen_pick_picture"),
    /** Прочитать слово (без звука) → выбрать картинку */
    READ_PICK_PICTURE("read_pick_picture"),
    /** Услышать слово → выбрать написанное слово */
    LISTEN_PICK_WORD("listen_pick_word"),
    /** Услышать звук → выбрать буквы, которыми он пишется */
    PICK_SOUND("pick_sound");

    companion object {
        fun fromJson(s: String): TaskType? = entries.firstOrNull { it.json == s }
    }
}

/**
 * Задание с мгновенной проверкой.
 * @param target что загадано: слово (text) или id фоникса для PICK_SOUND
 * @param options варианты: слова (для картинок — их эмодзи берутся из словаря) или id фониксов
 * @param answer правильный вариант (одно из options)
 */
data class LessonTask(
    val type: TaskType,
    val target: String,
    val options: List<String>,
    val answer: String
)

/** Модуль — группа уроков. */
data class Module(
    val number: Int,
    val title: String,
    val emoji: String
)

/** Урок курса. */
data class Lesson(
    val id: String,
    val module: Int,
    val order: Int,
    val title: String,
    val phonicIds: List<String>,
    val words: List<Word>,
    val sightWords: List<Word>,
    val story: Story?,
    val tasks: List<LessonTask>,
    /** id урока для повторения в начале; null — взять предыдущий по порядку */
    val reviewOf: String?
)

/** Весь курс после слияния встроенного контента и пользовательских файлов. */
data class Course(
    val modules: List<Module>,
    val lessons: List<Lesson>,               // отсортированы: модуль, порядок
    val phonics: Map<String, Phonic>,
    val alphabet: List<LetterCard>,
    val tales: List<Story>,
    val wordIndex: Map<String, Word>          // ключ — слово в нижнем регистре
) {
    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }

    fun lessonsOf(module: Int): List<Lesson> = lessons.filter { it.module == module }

    /** Урок для повторения: указанный явно или предыдущий по общему порядку. */
    fun reviewFor(lesson: Lesson): Lesson? {
        lesson.reviewOf?.let { id -> return lesson(id) }
        val i = lessons.indexOfFirst { it.id == lesson.id }
        return if (i > 0) lessons[i - 1] else null
    }

    /** Эмодзи для слова (если есть в словаре). */
    fun emojiOf(word: String): String = wordIndex[word.lowercase()]?.emoji.orEmpty()
}

/** Промежуточный «пакет» контента — содержимое одного JSON-файла. */
data class ContentPack(
    val modules: List<Module> = emptyList(),
    val phonics: List<Phonic> = emptyList(),
    val alphabet: List<LetterCard> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    val tales: List<Story> = emptyList()
)
