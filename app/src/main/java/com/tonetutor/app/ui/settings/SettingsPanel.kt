
package com.tonetutor.app.ui.settings

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.*

@Composable
fun SettingsPanel(
    tts: TextToSpeech,
    onClose: () -> Unit
) {

    val voices = tts.voices?.toList() ?: emptyList()
    var selected by remember { mutableStateOf<android.speech.tts.Voice?>(null) }

    Surface(tonalElevation = 8.dp) {

        Column(Modifier.padding(16.dp)) {

            Text("Voice Selection", style = MaterialTheme.typography.titleMedium)

            Spacer(Modifier.height(8.dp))

            voices.take(5).forEach { voice ->

                Button(
                    onClick = {
                        selected = voice
                        tts.voice = voice
                        tts.speak(
                            "Voice preview.",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "preview"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(voice.name)
                }

                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(12.dp))

            Button(onClick = onClose) {
                Text("Close Settings")
            }
        }
    }
}
