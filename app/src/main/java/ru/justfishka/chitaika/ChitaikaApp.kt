package ru.justfishka.chitaika

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ru.justfishka.chitaika.data.ContentRepository
import ru.justfishka.chitaika.data.ProgressStore
import ru.justfishka.chitaika.data.SettingsStore
import ru.justfishka.chitaika.tts.TtsManager

/**
 * Класс приложения — «контейнер зависимостей».
 * Здесь живут объекты, общие для всех экранов: контент, прогресс, настройки и TTS.
 * ViewModel'и получают их через (application as ChitaikaApp).
 */
class ChitaikaApp : Application() {

    /** Область корутин уровня приложения (загрузка контента). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    lateinit var content: ContentRepository
        private set
    lateinit var progress: ProgressStore
        private set
    lateinit var settings: SettingsStore
        private set
    lateinit var tts: TtsManager
        private set

    override fun onCreate() {
        super.onCreate()
        content = ContentRepository(this)
        progress = ProgressStore(this)
        settings = SettingsStore(this)
        tts = TtsManager(this)

        // Применяем сохранённые параметры речи
        val s = settings.settings.value
        tts.speechRate = s.speechRate
        tts.pitch = s.pitch

        // Контент грузим сразу в фоне
        appScope.launch { content.load() }
    }
}
