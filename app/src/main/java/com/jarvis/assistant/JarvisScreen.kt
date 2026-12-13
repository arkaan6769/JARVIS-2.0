package com.jarvis.assistant

import android.app.Activity
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ai.Command
import com.jarvis.assistant.ai.CommandParser
import com.jarvis.assistant.executor.ActionExecutor

private val Cyan = Color(0xFF35E0FF)
private val Night = Color(0xFF02070F)

@Composable
fun JarvisScreen(speak: (String) -> Unit) {
    val context = LocalContext.current
    val executor = remember { ActionExecutor(context) }
    var input by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<String>() }

    fun run(text: String) {
        if (text.isBlank()) return
        var command = CommandParser.parse(text)
        if (command == Command.Unknown && pending.isNotEmpty()) command = CommandParser.parse(pending + text)
        pending = (command as? Command.Ask)?.prefix ?: ""
        val reply = executor.execute(command)
        history.add(0, "Anda: $text\nJARVIS: $reply")
        input = ""
        speak(reply)
    }

    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            run(it.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty())
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Night, surface = Night)) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.background(Night).safeDrawingPadding().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Canvas(Modifier.size(150.dp)) {
                    drawCircle(Cyan, size.minDimension / 2.1f, style = Stroke(3.dp.toPx()))
                    drawCircle(Cyan.copy(alpha = 0.3f), size.minDimension / 3f, style = Stroke(10.dp.toPx()))
                }
                OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Ketik perintah") })
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { run(input) }) { Text("Kirim") }
                    OutlinedButton(onClick = {
                        runCatching { voice.launch(speechIntent()) }
                            .onFailure { history.add(0, "Pengenal suara tidak tersedia.") }
                    }) { Text("Bicara") }
                    TextButton(onClick = { history.clear() }) { Text("Hapus riwayat") }
                }
                LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                    items(history) { Text(it, Modifier.padding(vertical = 6.dp)) }
                }
            }
        }
    }
}
