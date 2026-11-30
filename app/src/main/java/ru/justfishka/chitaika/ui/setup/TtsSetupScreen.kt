package ru.justfishka.chitaika.ui.setup

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.justfishka.chitaika.tts.TtsManager
import ru.justfishka.chitaika.ui.components.BigButton
import ru.justfishka.chitaika.ui.theme.Brand
import ru.justfishka.chitaika.ui.theme.Mint
import ru.justfishka.chitaika.ui.theme.Sky

/** Открыть системные настройки синтеза речи (с запасными вариантами для разных прошивок). */
fun openTtsSettings(context: Context) {
    val intents = listOf(
        Intent("com.android.settings.TTS_SETTINGS"),
        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
        Intent(Settings.ACTION_SETTINGS)
    )
    for (i in intents) {
        try {
            context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (e: ActivityNotFoundException) {
        } catch (e: SecurityException) {
        }
    }
}

/** Попросить движок скачать/установить голосовые данные. */
fun installTtsData(context: Context) {
    try {
        context.startActivity(
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        openTtsSettings(context)
    }
}

/**
 * Экран первого запуска: если синтез речи недоступен или нет английского голоса,
 * объясняем, как его включить, и даём кнопки прямо в нужные настройки.
 */
@Composable
fun TtsSetupScreen(state: TtsManager.State, onRecheck: () -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val problem = when (state) {
        is TtsManager.State.Failed -> "На телефоне не работает синтез речи (озвучка текста)."
        is TtsManager.State.Ready -> "Не найден английский голос, работающий без интернета."
        TtsManager.State.Initializing -> "Проверяем озвучку…"
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🔇", fontSize = 72.sp)
        Text("Нужна настройка озвучки", style = MaterialTheme.typography.headlineMedium, color = Brand)
        Spacer(Modifier.height(8.dp))
        Text(problem, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Text(
            """
            Это экран для взрослого. Чтобы приложение говорило по-английски без интернета:

            1. Нажмите «Открыть настройки синтеза речи».
               (Путь вручную: Настройки → Система → Язык и ввод → Синтез речи / «Озвучивание текста».
               На Samsung: Настройки → Общие настройки → Язык → Синтез речи.)
            2. Выберите движок «Синтезатор речи Google» (Speech Services by Google).
               Если его нет — установите его из магазина приложений.
            3. Нажмите ⚙ рядом с движком → «Установка голосовых данных» → English (United States) → скачать.
               Для русских подсказок скачайте и «Русский».
            4. Вернитесь сюда и нажмите «Проверить снова».

            Интернет нужен только один раз — для скачивания голоса.
            """.trimIndent(),
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .padding(14.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        BigButton("Открыть настройки синтеза речи", "⚙️", Brand, Modifier.fillMaxWidth()) { openTtsSettings(context) }
        Spacer(Modifier.height(10.dp))
        BigButton("Установить голосовые данные", "⬇️", Sky, Modifier.fillMaxWidth()) { installTtsData(context) }
        Spacer(Modifier.height(10.dp))
        BigButton("Проверить снова", "🔁", Mint, Modifier.fillMaxWidth(), onClick = onRecheck)
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onContinue) { Text("Продолжить без звука") }
    }
}
