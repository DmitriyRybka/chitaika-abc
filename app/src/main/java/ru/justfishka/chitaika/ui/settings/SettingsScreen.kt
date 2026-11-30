package ru.justfishka.chitaika.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.justfishka.chitaika.tts.TtsManager
import ru.justfishka.chitaika.ui.components.TopBar
import ru.justfishka.chitaika.ui.setup.openTtsSettings
import ru.justfishka.chitaika.ui.theme.Coral
import ru.justfishka.chitaika.ui.theme.Mint

/**
 * Настройки (для взрослого): голос, скорость, высота, тест озвучки,
 * импорт своих уроков, сброс прогресса.
 */
@Composable
fun SettingsScreen(onBack: () -> Unit, vm: SettingsViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val ttsState by vm.ttsState.collectAsStateWithLifecycle()
    val engines by vm.engines.collectAsStateWithLifecycle()
    val customFiles by vm.customFiles.collectAsStateWithLifecycle()
    val errors by vm.contentErrors.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var confirmReset by remember { mutableStateOf(false) }

    // Слайдеры двигаем локально, сохраняем по отпусканию пальца
    var rate by remember(settings.speechRate) { mutableFloatStateOf(settings.speechRate) }
    var pitch by remember(settings.pitch) { mutableFloatStateOf(settings.pitch) }

    // Системное окно выбора файлов (Download и любые папки) — без разрешений на память
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        vm.import(uris)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Настройки", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ---------- Состояние TTS ----------
            Section("🔊 Синтез речи")
            val status = when (val s = ttsState) {
                TtsManager.State.Initializing -> "⏳ Движок запускается…"
                is TtsManager.State.Failed -> "❌ ${s.reason}"
                is TtsManager.State.Ready ->
                    (if (s.englishOk) "✅ Английский голос: есть (офлайн)" else "⚠️ Английский офлайн-голос не найден") +
                        "\n" + (if (s.russianOk) "✅ Русский голос: есть" else "ℹ️ Русского голоса нет — подсказки будут только текстом") +
                        "\nДвижок: ${s.engine}"
            }
            Text(status, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(onClick = { openTtsSettings(context) }) { Text("Системные настройки") }
                Spacer(Modifier.padding(4.dp))
                OutlinedButton(onClick = vm::recheck) { Text("Проверить") }
            }

            // ---------- Выбор движка ----------
            Section("Движок озвучки")
            EngineRow("Системный по умолчанию", settings.enginePackage.isBlank()) { vm.selectEngine("") }
            engines.forEach { e ->
                EngineRow("${e.label}  (${e.packageName})", settings.enginePackage == e.packageName) {
                    vm.selectEngine(e.packageName)
                }
            }
            if (engines.isEmpty()) {
                Text("Движки не найдены. Установите «Синтезатор речи Google» из магазина приложений.", color = Coral)
            }

            // ---------- Скорость и высота ----------
            Section("Скорость речи: ${"%.2f".format(rate)}")
            Slider(
                value = rate,
                onValueChange = { rate = it },
                onValueChangeFinished = { vm.setRate(rate) },
                valueRange = 0.3f..1.5f
            )
            Section("Высота голоса: ${"%.2f".format(pitch)}")
            Slider(
                value = pitch,
                onValueChange = { pitch = it },
                onValueChangeFinished = { vm.setPitch(pitch) },
                valueRange = 0.5f..2.0f
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = vm::testVoice) { Text("▶ Тест озвучки") }
                Spacer(Modifier.padding(4.dp))
                TextButton(onClick = vm::resetVoice) { Text("По умолчанию") }
            }

            // ---------- Свои уроки ----------
            Section("📂 Свои уроки (JSON)")
            Text(
                "Выберите JSON-файлы уроков (например, из папки Download). " +
                    "Уроки с тем же id заменят встроенные, новые добавятся в карту. Пересборка не нужна.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Импорт файлов") }
                Spacer(Modifier.padding(4.dp))
                if (customFiles.isNotEmpty()) {
                    TextButton(onClick = vm::clearCustom) { Text("Удалить свои", color = Coral) }
                }
            }
            customFiles.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }

            message?.let { m ->
                Spacer(Modifier.height(8.dp))
                Text(
                    m,
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEFF7EF))
                        .clickable { vm.clearMessage() }
                        .padding(10.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (errors.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Замечания при загрузке контента:", color = Coral)
                errors.take(20).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            }

            // ---------- Сброс ----------
            Section("🧹 Прогресс")
            OutlinedButton(onClick = { confirmReset = true }) { Text("Сбросить прогресс", color = Coral) }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Сбросить прогресс?") },
            text = { Text("Все звёзды и пройденные уроки будут удалены.") },
            confirmButton = {
                TextButton(onClick = { vm.resetProgress(); confirmReset = false }) { Text("Сбросить", color = Coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Отмена", color = Mint) }
            }
        )
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(18.dp))
    Text(title, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun EngineRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
