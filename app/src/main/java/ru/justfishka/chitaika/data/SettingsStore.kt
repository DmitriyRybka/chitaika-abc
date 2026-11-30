package ru.justfishka.chitaika.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Настройки озвучки. */
data class AppSettings(
    /** Пакет выбранного TTS-движка; пусто — системный по умолчанию. */
    val enginePackage: String = "",
    /** Скорость речи: 1.0 — обычная. Для ребёнка по умолчанию медленнее. */
    val speechRate: Float = DEFAULT_RATE,
    /** Высота голоса: 1.0 — обычная. */
    val pitch: Float = 1.0f
) {
    companion object {
        const val DEFAULT_RATE = 0.65f
    }
}

/** Хранилище настроек в SharedPreferences. */
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun read() = AppSettings(
        enginePackage = prefs.getString("engine", "").orEmpty(),
        speechRate = prefs.getFloat("rate", AppSettings.DEFAULT_RATE),
        pitch = prefs.getFloat("pitch", 1.0f)
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val s = transform(_settings.value)
        prefs.edit()
            .putString("engine", s.enginePackage)
            .putFloat("rate", s.speechRate)
            .putFloat("pitch", s.pitch)
            .apply()
        _settings.value = s
    }
}
