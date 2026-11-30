package ru.justfishka.chitaika.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Источник контента курса.
 *
 * 1. Читает все *.json из assets/course (встроенный курс).
 * 2. Поверх них — *.json из внутренней папки filesDir/custom (свои уроки).
 *    Совпадающие id заменяют встроенные, новые — добавляются.
 * 3. Свои файлы попадают в custom через «Импорт» в настройках: системное окно выбора
 *    файлов (папка Download и любые другие) — без разрешений на доступ к памяти.
 */
class ContentRepository(private val context: Context) {

    private val _course = MutableStateFlow<Course?>(null)
    /** Текущий курс; null — ещё загружается. */
    val course: StateFlow<Course?> = _course.asStateFlow()

    private val _errors = MutableStateFlow<List<String>>(emptyList())
    /** Ошибки разбора JSON (показываются в настройках). */
    val errors: StateFlow<List<String>> = _errors.asStateFlow()

    private val customDir: File get() = File(context.filesDir, "custom").apply { mkdirs() }

    /** Загрузить (или перезагрузить) курс. Выполняется в фоновом потоке. */
    suspend fun load() = withContext(Dispatchers.IO) {
        val errors = mutableListOf<String>()
        val packs = mutableListOf<ContentPack>()

        // Встроенные файлы — в алфавитном порядке (alphabet, module1..5, phonics, tales)
        val assetNames = context.assets.list(ASSET_DIR).orEmpty().filter { it.endsWith(".json") }.sorted()
        for (name in assetNames) {
            try {
                val text = context.assets.open("$ASSET_DIR/$name").bufferedReader().use { it.readText() }
                packs += ContentParser.parsePack(text, name, errors)
            } catch (e: Exception) {
                errors += "$name: ${e.message}"
            }
        }
        // Пользовательские файлы
        for (file in customFiles()) {
            try {
                packs += ContentParser.parsePack(file.readText(), "свой: ${file.name}", errors)
            } catch (e: Exception) {
                errors += "свой: ${file.name}: ${e.message}"
            }
        }
        _course.value = merge(packs)
        _errors.value = errors
    }

    /** Список импортированных файлов. */
    fun customFiles(): List<File> =
        customDir.listFiles { f -> f.isFile && f.name.endsWith(".json", ignoreCase = true) }
            ?.sortedBy { it.name }.orEmpty()

    /**
     * Импортировать JSON-файлы, выбранные пользователем.
     * Файл копируется только если он корректный JSON. Возвращает текстовый отчёт.
     */
    suspend fun import(uris: List<Uri>): String = withContext(Dispatchers.IO) {
        val report = StringBuilder()
        for (uri in uris) {
            val name = displayName(uri) ?: "lesson_${System.currentTimeMillis()}.json"
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("не удалось открыть")
                val errs = mutableListOf<String>()
                val pack = ContentParser.parsePack(text, name, errs)
                val count = pack.lessons.size + pack.tales.size + pack.phonics.size + pack.alphabet.size
                if (count == 0) error("в файле не найдено ни уроков, ни сказок")
                val safeName = name.replace(Regex("[^A-Za-z0-9._\\-а-яА-ЯёЁ]"), "_")
                    .let { if (it.endsWith(".json", true)) it else "$it.json" }
                File(customDir, safeName).writeText(text)
                report.append("✅ $name: уроков ${pack.lessons.size}, сказок ${pack.tales.size}")
                if (errs.isNotEmpty()) report.append(" (замечаний: ${errs.size})")
                report.append('\n')
            } catch (e: Exception) {
                report.append("❌ $name: ${e.message}\n")
            }
        }
        load()
        report.toString().trim()
    }

    /** Удалить все свои уроки и вернуться к встроенному курсу. */
    suspend fun clearCustom() = withContext(Dispatchers.IO) {
        customFiles().forEach { it.delete() }
        load()
    }

    private fun displayName(uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }

    /** Слияние пакетов: последующие перекрывают предыдущие по ключу. */
    private fun merge(packs: List<ContentPack>): Course {
        val modules = LinkedHashMap<Int, Module>()
        val phonics = LinkedHashMap<String, Phonic>()
        val alphabet = LinkedHashMap<String, LetterCard>()
        val lessons = LinkedHashMap<String, Lesson>()
        val tales = LinkedHashMap<String, Story>()
        for (p in packs) {
            p.modules.forEach { modules[it.number] = it }
            p.phonics.forEach { phonics[it.id] = it }
            p.alphabet.forEach { alphabet[it.letter.uppercase()] = it }
            p.lessons.forEach { lessons[it.id] = it }
            p.tales.forEach { tales[it.id] = it }
        }
        // Для уроков из модулей без описания создаём модуль-заглушку
        lessons.values.map { it.module }.distinct().forEach { n ->
            modules.getOrPut(n) { Module(n, if (n >= 6) "Мои уроки" else "Модуль $n", "⭐") }
        }

        val sortedLessons = lessons.values.sortedWith(compareBy({ it.module }, { it.order }, { it.id }))

        // Словарь всех слов (для эмодзи в заданиях)
        val wordIndex = HashMap<String, Word>()
        sortedLessons.forEach { l -> (l.words + l.sightWords).forEach { w -> wordIndex.putIfAbsent(w.text.lowercase(), w) } }
        alphabet.values.forEach { a ->
            if (a.word.isNotBlank()) {
                wordIndex.putIfAbsent(a.word.lowercase(), Word(a.word, emptyList(), a.emoji, a.ru, false))
            }
        }

        // Уроки без заданий получают автоматически сгенерированные
        val allWords = wordIndex.values.toList()
        val withTasks = sortedLessons.map { l ->
            if (l.tasks.isNotEmpty()) l else l.copy(tasks = TaskGenerator.generate(l, allWords, phonics))
        }

        return Course(
            modules = modules.values.sortedBy { it.number },
            lessons = withTasks,
            phonics = phonics,
            alphabet = alphabet.values.sortedBy { it.letter },
            tales = tales.values.toList(),
            wordIndex = wordIndex
        )
    }

    private companion object {
        const val ASSET_DIR = "course"
    }
}
