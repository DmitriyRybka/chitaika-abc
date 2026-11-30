package ru.justfishka.chitaika.ui

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.justfishka.chitaika.ChitaikaApp
import ru.justfishka.chitaika.data.Course
import ru.justfishka.chitaika.tts.TtsManager
import ru.justfishka.chitaika.ui.alphabet.AlphabetScreen
import ru.justfishka.chitaika.ui.components.rememberTts
import ru.justfishka.chitaika.ui.home.HomeScreen
import ru.justfishka.chitaika.ui.lesson.LessonScreen
import ru.justfishka.chitaika.ui.lessons.LessonMapScreen
import ru.justfishka.chitaika.ui.progress.ProgressScreen
import ru.justfishka.chitaika.ui.reader.TaleReaderScreen
import ru.justfishka.chitaika.ui.reader.TalesScreen
import ru.justfishka.chitaika.ui.settings.SettingsScreen
import ru.justfishka.chitaika.ui.setup.TtsSetupScreen

/** Экраны приложения. Навигация — простой стек в MainViewModel (переживает поворот экрана). */
sealed interface Screen {
    data object Home : Screen
    data object Alphabet : Screen
    data object LessonMap : Screen
    /** nonce — чтобы при каждом открытии урока создавалась новая ViewModel (урок с начала). */
    data class Lesson(val id: String, val nonce: Long = System.nanoTime()) : Screen
    data object Tales : Screen
    data class Tale(val id: String) : Screen
    data object Progress : Screen
    data object Settings : Screen
}

/** Общая ViewModel: навигация, курс, прогресс, состояние TTS. */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ChitaikaApp

    val course: StateFlow<Course?> = app.content.course
    val stars: StateFlow<Map<String, Int>> = app.progress.stars
    val ttsState: StateFlow<TtsManager.State> = app.tts.state
    val settings = app.settings.settings

    private val _stack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
    val stack: StateFlow<List<Screen>> = _stack.asStateFlow()

    /** «Продолжить без звука» — предупреждение скрывается до следующего запуска. */
    private val _ttsWarningDismissed = MutableStateFlow(false)
    val ttsWarningDismissed: StateFlow<Boolean> = _ttsWarningDismissed.asStateFlow()

    fun open(screen: Screen) {
        app.tts.stop()
        _stack.value = _stack.value + screen
    }

    /** Заменить верхний экран (например, «следующий урок»). */
    fun replace(screen: Screen) {
        app.tts.stop()
        _stack.value = _stack.value.dropLast(1) + screen
    }

    fun back() {
        app.tts.stop()
        if (_stack.value.size > 1) _stack.value = _stack.value.dropLast(1)
    }

    fun dismissTtsWarning() {
        _ttsWarningDismissed.value = true
    }

    fun recheckTts() = app.tts.reinit()

    fun isUnlocked(course: Course, lesson: ru.justfishka.chitaika.data.Lesson, stars: Map<String, Int>) =
        app.progress.isUnlocked(course, lesson, stars)
}

/** Корневой Composable: выбирает, какой экран показать. */
@Composable
fun AppRoot(vm: MainViewModel = viewModel()) {
    val stack by vm.stack.collectAsStateWithLifecycle()
    val course by vm.course.collectAsStateWithLifecycle()
    val ttsState by vm.ttsState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val dismissed by vm.ttsWarningDismissed.collectAsStateWithLifecycle()
    val tts = rememberTts()

    // Применяем скорость и высоту речи при каждом изменении настроек
    LaunchedEffect(settings.speechRate, settings.pitch) {
        tts.speechRate = settings.speechRate
        tts.pitch = settings.pitch
    }

    // Системная кнопка «назад» — к предыдущему экрану (на главном — выход)
    BackHandler(enabled = stack.size > 1) { vm.back() }

    // Первый запуск / нет английского голоса — показываем инструкцию по настройке TTS
    val state = ttsState
    val needSetup = !dismissed && when (state) {
        is TtsManager.State.Failed -> true
        is TtsManager.State.Ready -> !state.englishOk
        TtsManager.State.Initializing -> false
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val c = course
        when {
            needSetup -> TtsSetupScreen(
                state = state,
                onRecheck = vm::recheckTts,
                onContinue = vm::dismissTtsWarning
            )
            c == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            else -> when (val screen = stack.last()) {
                Screen.Home -> HomeScreen(onOpen = vm::open)
                Screen.Alphabet -> AlphabetScreen(c, onBack = vm::back)
                Screen.LessonMap -> LessonMapScreen(
                    course = c,
                    vm = vm,
                    onBack = vm::back,
                    onOpenLesson = { vm.open(Screen.Lesson(it)) }
                )
                is Screen.Lesson -> LessonScreen(
                    lessonId = screen.id,
                    instanceKey = "${screen.id}#${screen.nonce}",
                    onBack = vm::back,
                    onNextLesson = { vm.replace(Screen.Lesson(it)) }
                )
                Screen.Tales -> TalesScreen(c, onBack = vm::back, onOpen = { vm.open(Screen.Tale(it)) })
                is Screen.Tale -> TaleReaderScreen(c, screen.id, onBack = vm::back)
                Screen.Progress -> ProgressScreen(c, vm, onBack = vm::back)
                Screen.Settings -> SettingsScreen(onBack = vm::back)
            }
        }
    }
}
