package ru.justfishka.chitaika

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ru.justfishka.chitaika.ui.AppRoot
import ru.justfishka.chitaika.ui.theme.ChitaikaTheme

/**
 * Единственная Activity. Весь интерфейс — на Jetpack Compose (AppRoot).
 *
 * Жизненный цикл озвучки:
 *  • onCreate — движок TTS запускается заранее, чтобы первая озвучка была без задержки;
 *  • onStop (свернули) — озвучку НЕ останавливаем, фраза договаривается;
 *  • onDestroy при закрытии (isFinishing) — останавливаем и освобождаем движок (shutdown).
 *    При повороте экрана движок не трогаем.
 */
class MainActivity : ComponentActivity() {

    private val app: ChitaikaApp get() = application as ChitaikaApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app.tts.init(app.settings.settings.value.enginePackage)
        setContent {
            ChitaikaTheme {
                AppRoot()
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            app.tts.shutdown()
        }
        super.onDestroy()
    }
}
