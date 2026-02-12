
package com.tonetutor.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonetutor.app.engine.*
import com.tonetutor.app.ui.overlay.FingerOverlay
import com.tonetutor.app.ui.settings.SettingsPanel
import com.tonetutor.app.ui.theme.ToneTutorTheme
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermission()

        tts = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS)
                tts.language = Locale.US
        }

        setContent {
            ToneTutorTheme {
                AppScreen(tts)
            }
        }
    }

    private fun requestPermission() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

@Composable
fun AppScreen(tts: TextToSpeech) {

    val recorder = remember { RecordingEngine() }
    val analyzer = remember { AnalysisEngine() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember { mutableStateOf("Idle") }
    var feedback by remember { mutableStateOf("") }
    var showOverlay by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val file = File(context.filesDir, "recording.pcm")

    Box(Modifier.fillMaxSize()) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {

            Button(onClick = { showSettings = true }) {
                Text("Settings")
            }

            Spacer(Modifier.height(8.dp))

            Button(onClick = {
                recorder.startRecording(file)
                status = "Recording…"
                showOverlay = false
            }) { Text("Record") }

            Spacer(Modifier.height(8.dp))

            Button(onClick = {
                recorder.stopRecording()
                status = "Stopped"
            }) { Text("Stop") }

            Spacer(Modifier.height(8.dp))

            Button(onClick = {
                status = "Analyzing…"
                scope.launch {
                    feedback = analyzer.analyze(file)
                    status = "Analysis complete"
                    showOverlay = true
                    tts.speak(feedback, TextToSpeech.QUEUE_FLUSH, null, "analysis")
                }
            }) { Text("Analyze") }

            Spacer(Modifier.height(16.dp))

            Text(status)
            Text(feedback)
        }

        FingerOverlay(showOverlay)

        if (showSettings) {
            SettingsPanel(tts) { showSettings = false }
        }
    }
}
