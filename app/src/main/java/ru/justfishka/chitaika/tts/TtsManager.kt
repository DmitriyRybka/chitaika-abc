package ru.justfishka.chitaika.tts

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.justfishka.chitaika.data.Lang
import ru.justfishka.chitaika.data.Segment
import java.util.Locale

/**
 * Обёртка над системным синтезом речи android.speech.tts.TextToSpeech.
 *
 * Что умеет:
 *  • инициализация заранее (при старте приложения), чтобы «Слушать»/«Повторить» звучали без задержки;
 *  • проверка английского и русского голоса, выбор только офлайн-голосов;
 *  • очередь сегментов: каждый сегмент произносится отдельно, ПЕРЕД ним включается подсветка,
 *    ПОСЛЕ onDone — гаснет, затем пауза и следующий сегмент;
 *  • «Повторить»: stop() и мгновенный перезапуск последней очереди;
 *  • смена движка, скорости и высоты голоса;
 *  • аккуратное завершение (shutdown) и ленивое пересоздание.
 *
 * Все публичные методы вызываются с главного потока. Колбэки TTS приходят
 * из служебного потока и перекладываются в главный через Handler.
 */
class TtsManager(context: Context) {

    /** Состояние движка для UI. */
    sealed interface State {
        /** Движок запускается. */
        data object Initializing : State

        /**
         * Движок готов.
         * @param englishOk английский голос установлен и работает офлайн
         * @param russianOk русский голос доступен (для подсказок интерфейса)
         * @param engine пакет движка, который реально используется
         */
        data class Ready(val englishOk: Boolean, val russianOk: Boolean, val engine: String) : State

        /** Движок не запустился (нет ни одного TTS или ошибка). */
        data class Failed(val reason: String) : State
    }

    /** Какой сегмент какой очереди сейчас звучит. key — метка очереди от экрана. */
    data class Highlight(val key: String, val index: Int)

    /** Установленный в системе движок TTS. */
    data class EngineInfo(val packageName: String, val label: String)

    private val appContext = context.applicationContext
    /** Главный поток: колбэк инициализации. */
    private val main = Handler(Looper.getMainLooper())
    /** Отдельный Handler для очереди: stop() чистит только его и не трогает инициализацию. */
    private val queueHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow<State>(State.Initializing)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _highlight = MutableStateFlow<Highlight?>(null)
    /** Текущая подсветка; null — ничего не звучит или пауза между сегментами. */
    val highlight: StateFlow<Highlight?> = _highlight.asStateFlow()

    private val _speakingKey = MutableStateFlow<String?>(null)
    /** Метка очереди, которая сейчас проигрывается (null — тишина). */
    val speakingKey: StateFlow<String?> = _speakingKey.asStateFlow()

    private var tts: TextToSpeech? = null
    private var enginePackage: String = ""
    private var initToken = 0          // защищает от колбэков «старого» движка
    private var enVoice: Voice? = null
    private var ruVoice: Voice? = null
    private var currentLang: Lang? = null
    private var englishOk = false
    private var russianOk = false

    // ---- очередь сегментов ----
    private var generation = 0L        // растёт при каждом stop()/новой очереди
    private var queueKey = ""
    private var queue: List<Segment> = emptyList()
    private var position = 0
    private var onQueueDone: (() -> Unit)? = null
    private var lastKey = ""
    private var lastQueue: List<Segment> = emptyList()
    /** Запрос, пришедший до готовности движка, — проиграем сразу после инициализации. */
    private var pending: Triple<String, List<Segment>, (() -> Unit)?>? = null

    var speechRate: Float = 0.65f
    var pitch: Float = 1.0f

    // =====================================================================
    // Инициализация
    // =====================================================================

    /**
     * Запустить движок. Повторный вызов с тем же движком ничего не делает.
     * @param engine пакет движка ("" — системный по умолчанию)
     */
    fun init(engine: String = enginePackage) {
        if (tts != null && engine == enginePackage && _state.value !is State.Failed) return
        releaseEngine()
        enginePackage = engine
        _state.value = State.Initializing
        val token = ++initToken
        val listener = TextToSpeech.OnInitListener { status ->
            // Конструктор может вызвать колбэк синхронно — откладываем, чтобы поле tts уже было присвоено
            main.post { if (token == initToken) onInit(status) }
        }
        tts = try {
            if (engine.isBlank()) TextToSpeech(appContext, listener)
            else TextToSpeech(appContext, listener, engine)
        } catch (e: Exception) {
            Log.e(TAG, "TTS constructor failed", e)
            _state.value = State.Failed("Не удалось запустить синтез речи: ${e.message}")
            null
        }
    }

    /** Перезапустить проверку (кнопка «Проверить снова» — например, после установки голоса). */
    fun reinit() {
        releaseEngine()
        init(enginePackage)
    }

    private fun onInit(status: Int) {
        val t = tts
        if (status != TextToSpeech.SUCCESS || t == null) {
            _state.value = State.Failed("Движок синтеза речи не найден или не запустился")
            return
        }
        t.setOnUtteranceProgressListener(progressListener)

        // Ищем голоса, которые работают без интернета
        val voices: Set<Voice> = try { t.voices ?: emptySet() } catch (e: Exception) { emptySet() }
        enVoice = pickOfflineVoice(voices, "en", "US")
        ruVoice = pickOfflineVoice(voices, "ru", "RU")

        val enAvail = t.isLanguageAvailable(Locale.US) >= TextToSpeech.LANG_AVAILABLE
        val ruAvail = t.isLanguageAvailable(RU) >= TextToSpeech.LANG_AVAILABLE
        // Некоторые движки не отдают список голосов — тогда верим isLanguageAvailable
        englishOk = enAvail && (enVoice != null || voices.isEmpty())
        russianOk = ruAvail && (ruVoice != null || voices.isEmpty())

        currentLang = null
        applyLang(Lang.EN)

        _state.value = State.Ready(
            englishOk = englishOk,
            russianOk = russianOk,
            engine = enginePackage.ifBlank { t.defaultEngine.orEmpty() }
        )
        Log.i(TAG, "TTS ready: en=$englishOk (${enVoice?.name}), ru=$russianOk (${ruVoice?.name})")

        // Проигрываем отложенный запрос
        pending?.let { (key, segs, done) ->
            pending = null
            speak(key, segs, done)
        }
    }

    /**
     * Выбор офлайн-голоса: нужный язык, не требует сети, установлен;
     * предпочтение — нужной стране и более высокому качеству.
     */
    private fun pickOfflineVoice(voices: Set<Voice>, language: String, country: String): Voice? =
        voices.asSequence()
            .filter { it.locale.language == language }
            .filter { !it.isNetworkConnectionRequired }
            .filter { it.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true }
            .sortedWith(
                compareByDescending<Voice> { it.locale.country == country }
                    .thenByDescending { it.quality }
                    .thenBy { it.latency }
            )
            .firstOrNull()

    /** Список установленных движков (для настроек). */
    fun engines(): List<EngineInfo> =
        try {
            tts?.engines.orEmpty().map { EngineInfo(it.name, it.label) }
        } catch (e: Exception) {
            emptyList()
        }

    // =====================================================================
    // Произношение
    // =====================================================================

    /**
     * Проиграть очередь сегментов. Текущее звучание прерывается.
     * @param key метка очереди — по ней экран понимает, что подсвечивать
     * @param onDone вызывается после последнего сегмента (не вызывается при прерывании)
     */
    fun speak(key: String, segments: List<Segment>, onDone: (() -> Unit)? = null) {
        lastKey = key
        lastQueue = segments
        if (_state.value !is State.Ready) {
            // Движок ещё не готов — запомним и проиграем после инициализации
            pending = Triple(key, segments, onDone)
            if (tts == null) init()
            return
        }
        stopInternal()
        queueKey = key
        queue = segments
        position = 0
        onQueueDone = onDone
        _speakingKey.value = key
        speakCurrent(generation)
    }

    /** Проговорить одну английскую фразу. */
    fun speakEn(key: String, text: String) = speak(key, listOf(Segment(text, Lang.EN)))

    /** «Повторить»: прервать и мгновенно проиграть последнюю очередь заново. */
    fun repeat() {
        if (lastQueue.isNotEmpty()) speak(lastKey, lastQueue)
    }

    /** Остановить звучание и очистить очередь. */
    fun stop() {
        pending = null
        stopInternal()
    }

    private fun stopInternal() {
        generation++
        queueHandler.removeCallbacksAndMessages(null)
        try { tts?.stop() } catch (e: Exception) { }
        queue = emptyList()
        onQueueDone = null
        _highlight.value = null
        _speakingKey.value = null
    }

    /** Произнести сегмент с текущей позиции очереди. */
    private fun speakCurrent(gen: Long) {
        if (gen != generation) return
        val t = tts
        if (position >= queue.size || t == null) {
            finishQueue()
            return
        }
        val seg = queue[position]
        // 1) включаем подсветку ПЕРЕД произношением
        _highlight.value = Highlight(queueKey, position)

        // Русский сегмент без русского голоса и пустые сегменты — только подсветка + пауза
        val skip = seg.say.isBlank() || (seg.lang == Lang.RU && !russianOk)
        val pos = position
        if (skip) {
            queueHandler.postDelayed({ onSegmentDone(gen, pos) }, maxOf(seg.pauseAfterMs, 350L))
            return
        }

        applyLang(seg.lang)
        t.setSpeechRate(speechRate)
        t.setPitch(pitch)

        val params = Bundle().apply {
            // Просим движок не ходить в сеть (флаг устаревший, но часть движков его учитывает;
            // основная гарантия офлайна — выбор голоса с isNetworkConnectionRequired == false)
            @Suppress("DEPRECATION")
            putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "false")
        }
        val utteranceId = "$gen#$position"
        val result = t.speak(seg.say, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (result == TextToSpeech.ERROR) {
            Log.w(TAG, "speak() error for '${seg.say}'")
            queueHandler.post { onSegmentDone(gen, pos) }
        }
    }

    /** 2) после onDone гасим подсветку, ждём паузу и переходим к следующему сегменту. */
    private fun onSegmentDone(gen: Long, pos: Int) {
        if (gen != generation || pos != position) return   // колбэк от прерванной очереди
        _highlight.value = null
        val pause = queue.getOrNull(pos)?.pauseAfterMs ?: 0L
        position++
        if (position >= queue.size) {
            finishQueue()
        } else {
            queueHandler.postDelayed({ speakCurrent(gen) }, pause)
        }
    }

    private fun finishQueue() {
        val done = onQueueDone
        onQueueDone = null
        queue = emptyList()
        _highlight.value = null
        _speakingKey.value = null
        done?.invoke()
    }

    /** Переключить голос/язык (только если он меняется — это не бесплатная операция). */
    private fun applyLang(lang: Lang) {
        val t = tts ?: return
        if (currentLang == lang) return
        currentLang = lang
        val voice = if (lang == Lang.EN) enVoice else ruVoice
        try {
            if (voice != null) t.voice = voice
            else t.language = if (lang == Lang.EN) Locale.US else RU
        } catch (e: Exception) {
            Log.w(TAG, "set voice failed", e)
            t.language = if (lang == Lang.EN) Locale.US else RU
        }
    }

    /** Колбэки прогресса синтеза: приходят НЕ в главном потоке. */
    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit

        override fun onDone(utteranceId: String?) = dispatchDone(utteranceId)

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) = dispatchDone(utteranceId)

        override fun onError(utteranceId: String?, errorCode: Int) {
            Log.w(TAG, "TTS error $errorCode for $utteranceId")
            dispatchDone(utteranceId)
        }

        override fun onStop(utteranceId: String?, interrupted: Boolean) = Unit
    }

    private fun dispatchDone(utteranceId: String?) {
        val parts = utteranceId?.split('#') ?: return
        val gen = parts.getOrNull(0)?.toLongOrNull() ?: return
        val pos = parts.getOrNull(1)?.toIntOrNull() ?: return
        queueHandler.post { onSegmentDone(gen, pos) }
    }

    // =====================================================================
    // Завершение
    // =====================================================================

    private fun releaseEngine() {
        stopInternal()
        initToken++
        try { tts?.shutdown() } catch (e: Exception) { }
        tts = null
        enVoice = null
        ruVoice = null
        currentLang = null
    }

    /** Полная остановка движка (вызывается из onDestroy при закрытии приложения). */
    fun shutdown() {
        pending = null
        releaseEngine()
        _state.value = State.Initializing
    }

    companion object {
        private const val TAG = "TtsManager"
        private val RU: Locale = Locale("ru", "RU")
    }
}
