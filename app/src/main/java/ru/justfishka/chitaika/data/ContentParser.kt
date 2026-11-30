package ru.justfishka.chitaika.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Разбор JSON-контента в модели. Используется встроенный в Android org.json —
 * без дополнительных библиотек и рефлексии.
 *
 * Каждый файл — «пакет» (ContentPack), все поля необязательны:
 * { "modules": [...], "phonics": [...], "alphabet": [...], "lessons": [...], "tales": [...] }
 * Подробная схема — в docs/LESSON_SCHEMA.md.
 */
object ContentParser {

    /**
     * Разобрать один файл.
     * @param source имя файла — для сообщений об ошибках
     * @param errors сюда складываются некритичные ошибки (битый урок не ломает весь файл)
     * @throws org.json.JSONException если файл вообще не JSON
     */
    fun parsePack(text: String, source: String, errors: MutableList<String>): ContentPack {
        // Убираем BOM, который иногда добавляют редакторы Windows
        val root = JSONObject(text.trimStart('﻿'))

        // Можно положить в файл один урок без обёртки — распознаём по полю "id" + "words"
        if (root.has("id") && (root.has("words") || root.has("phonics") && root.has("module"))) {
            val lesson = safe(errors, "$source: урок") { parseLesson(root) }
            return ContentPack(lessons = listOfNotNull(lesson))
        }

        return ContentPack(
            modules = root.optJSONArray("modules").objects().mapNotNull { o ->
                safe(errors, "$source: модуль") { parseModule(o) }
            },
            phonics = root.optJSONArray("phonics").objects().mapNotNull { o ->
                safe(errors, "$source: фоникс ${o.optString("id")}") { parsePhonic(o) }
            },
            alphabet = root.optJSONArray("alphabet").objects().mapNotNull { o ->
                safe(errors, "$source: буква ${o.optString("letter")}") { parseLetter(o) }
            },
            lessons = root.optJSONArray("lessons").objects().mapNotNull { o ->
                safe(errors, "$source: урок ${o.optString("id")}") { parseLesson(o) }
            },
            tales = root.optJSONArray("tales").objects().mapNotNull { o ->
                safe(errors, "$source: сказка ${o.optString("id")}") { parseStory(o) }
            }
        )
    }

    // ---------- отдельные сущности ----------

    private fun parseModule(o: JSONObject) = Module(
        number = o.getInt("number"),
        title = o.getString("title"),
        emoji = o.optString("emoji", "📘")
    )

    private fun parsePhonic(o: JSONObject): Phonic {
        val grapheme = o.getString("grapheme")
        return Phonic(
            id = o.optString("id", grapheme),
            grapheme = grapheme,
            say = o.optString("say", grapheme),
            hint = o.optString("hint", ""),
            examples = o.optJSONArray("examples").strings(),
            emoji = o.optString("emoji", "")
        )
    }

    private fun parseLetter(o: JSONObject) = LetterCard(
        letter = o.getString("letter"),
        name = o.optString("name", o.getString("letter")),
        sound = o.optString("sound", ""),
        word = o.optString("word", ""),
        emoji = o.optString("emoji", ""),
        ru = o.optString("ru", "")
    )

    private fun parseLesson(o: JSONObject): Lesson {
        val id = o.getString("id")
        return Lesson(
            id = id,
            module = o.optInt("module", 99),
            order = o.optInt("order", 0),
            title = o.optString("title", id),
            phonicIds = o.optJSONArray("phonics").strings(),
            words = parseWords(o.optJSONArray("words"), sight = false),
            sightWords = parseWords(o.optJSONArray("sightWords"), sight = true),
            story = o.optJSONObject("story")?.let { parseStory(it, fallbackId = "$id-story") },
            tasks = o.optJSONArray("tasks").objects().mapNotNull { parseTask(it) },
            // org.json возвращает строку "null" для JSON-null — отсекаем и её
            reviewOf = o.optString("reviewOf", "").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    /** Слово можно задать строкой "cat" или объектом {"text","parts","emoji","ru"}. */
    private fun parseWords(arr: JSONArray?, sight: Boolean): List<Word> {
        if (arr == null) return emptyList()
        val out = ArrayList<Word>(arr.length())
        for (i in 0 until arr.length()) {
            val item = arr.get(i)
            out += when (item) {
                is String -> Word(item, listOf(WordPart(item, null, false)), "", "", sight)
                is JSONObject -> {
                    val text = item.getString("text")
                    val parts = item.optJSONArray("parts").strings().map(::parsePart)
                    Word(
                        text = text,
                        parts = parts.ifEmpty { listOf(WordPart(text, null, false)) },
                        emoji = item.optString("emoji", ""),
                        ru = item.optString("ru", ""),
                        // Можно пометить sight-слово и внутри обычного списка
                        sight = sight || item.optBoolean("sight", false)
                    )
                }
                else -> continue
            }
        }
        return out
    }

    /**
     * Нотация части слова:
     *  "sh"     — буквы sh, фоникс с id "sh";
     *  "a:a_e"  — буква a, но звучит фоникс "a_e" (длинное «эй» в cake);
     *  "(e)"    — немая буква e.
     */
    private fun parsePart(raw: String): WordPart {
        val s = raw.trim()
        if (s.startsWith("(") && s.endsWith(")") && s.length > 2) {
            return WordPart(s.substring(1, s.length - 1), null, silent = true)
        }
        val colon = s.indexOf(':')
        return if (colon > 0) {
            WordPart(s.substring(0, colon), s.substring(colon + 1), silent = false)
        } else {
            WordPart(s, s.lowercase(), silent = false)
        }
    }

    private fun parseStory(o: JSONObject, fallbackId: String = "story"): Story {
        val arr = o.optJSONArray("sentences") ?: JSONArray()
        val sentences = ArrayList<Sentence>()
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> sentences += makeSentence(item, "")
                is JSONObject -> sentences += makeSentence(item.getString("text"), item.optString("ru", ""))
            }
        }
        return Story(
            id = o.optString("id", fallbackId),
            title = o.optString("title", ""),
            titleRu = o.optString("titleRu", ""),
            emoji = o.optString("emoji", "📖"),
            sentences = sentences
        )
    }

    /** Предложение автоматически режется на словесные сегменты по пробелам. */
    fun makeSentence(text: String, ru: String): Sentence {
        val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val says = tokens.map { cleanForSpeech(it) }
        return Sentence(text.trim(), ru, tokens, says)
    }

    /** Убираем пунктуацию по краям слова (апостроф внутри оставляем: don't). */
    fun cleanForSpeech(token: String): String =
        token.trim { !it.isLetterOrDigit() && it != '\'' }.trim('\'')

    private fun parseTask(o: JSONObject): LessonTask? {
        val type = TaskType.fromJson(o.optString("type")) ?: return null
        val target = o.optString("target", "")
        val options = o.optJSONArray("options").strings()
        if (target.isBlank() || options.size < 2) return null
        val answer = o.optString("answer", target)
        // Правильный ответ обязательно должен быть среди вариантов
        val fixed = if (answer in options) options else options + answer
        return LessonTask(type, target, fixed, answer)
    }

    // ---------- утилиты ----------

    private inline fun <T> safe(errors: MutableList<String>, what: String, block: () -> T): T? =
        try {
            block()
        } catch (e: Exception) {
            errors += "$what — ${e.message}"
            null
        }

    private fun JSONArray?.objects(): List<JSONObject> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optJSONObject(it) }
    }

    private fun JSONArray?.strings(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it, null) }.filter { it.isNotBlank() }
    }
}
