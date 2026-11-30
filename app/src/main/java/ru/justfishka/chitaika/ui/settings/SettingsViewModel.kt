package ru.justfishka.chitaika.ui.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.justfishka.chitaika.ChitaikaApp
import ru.justfishka.chitaika.data.AppSettings
import ru.justfishka.chitaika.data.Lang
import ru.justfishka.chitaika.data.Segment
import ru.justfishka.chitaika.tts.TtsManager

/** Логика экрана настроек: озвучка, свои уроки, сброс прогресса. */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ChitaikaApp
    private val tts = app.tts

    val settings: StateFlow<AppSettings> = app.settings.settings
    val ttsState: StateFlow<TtsManager.State> = tts.state
    val contentErrors: StateFlow<List<String>> = app.content.errors

    private val _engines = MutableStateFlow<List<TtsManager.EngineInfo>>(emptyList())
    val engines: StateFlow<List<TtsManager.EngineInfo>> = _engines.asStateFlow()

    private val _customFiles = MutableStateFlow<List<String>>(emptyList())
    val customFiles: StateFlow<List<String>> = _customFiles.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    /** Отчёт об импорте и прочие сообщения. */
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        // Список движков доступен только после инициализации TTS — обновляем при каждой смене состояния
        viewModelScope.launch {
            tts.state.collect { _engines.value = tts.engines() }
        }
        refreshCustom()
    }

    private fun refreshCustom() {
        _customFiles.value = app.content.customFiles().map { it.name }
    }

    fun setRate(v: Float) {
        app.settings.update { it.copy(speechRate = v) }
        tts.speechRate = v
    }

    fun setPitch(v: Float) {
        app.settings.update { it.copy(pitch = v) }
        tts.pitch = v
    }

    fun resetVoice() {
        setRate(AppSettings.DEFAULT_RATE)
        setPitch(1.0f)
    }

    /** Выбор движка: сохраняем и перезапускаем TTS с ним. */
    fun selectEngine(pkg: String) {
        app.settings.update { it.copy(enginePackage = pkg) }
        tts.init(pkg)
    }

    /** Тестовый пример озвучки: английский + русский голос. */
    fun testVoice() {
        tts.speak(
            "test",
            listOf(
                Segment("Hello! Let's read.", Lang.EN, 400L),
                Segment("cat. ship. cake.", Lang.EN, 500L),
                Segment("А это русский голос для подсказок.", Lang.RU)
            )
        )
    }

    fun recheck() = tts.reinit()

    fun import(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _message.value = "Импорт…"
            _message.value = app.content.import(uris)
            refreshCustom()
        }
    }

    fun clearCustom() {
        viewModelScope.launch {
            app.content.clearCustom()
            refreshCustom()
            _message.value = "Свои уроки удалены, восстановлен встроенный курс"
        }
    }

    fun resetProgress() {
        app.progress.reset()
        _message.value = "Прогресс сброшен"
    }

    fun clearMessage() {
        _message.value = null
    }
}
