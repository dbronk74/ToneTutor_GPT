
package com.tonetutor.app.engine

import android.media.*
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream

class RecordingEngine {

    private var audioRecord: AudioRecord? = null
    private var job: Job? = null

    fun startRecording(file: File) {
        val rate = 44100
        val config = AudioFormat.CHANNEL_IN_MONO
        val format = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(rate, config, format)

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            rate, config, format, bufferSize
        )

        audioRecord?.startRecording()

        job = CoroutineScope(Dispatchers.IO).launch {
            val buffer = ByteArray(bufferSize)
            val stream = FileOutputStream(file)

            while (isActive) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (read > 0) stream.write(buffer, 0, read)
            }

            stream.close()
        }
    }

    fun stopRecording() {
        job?.cancel()
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}
