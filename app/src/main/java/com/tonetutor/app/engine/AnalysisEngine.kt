
package com.tonetutor.app.engine

import kotlinx.coroutines.delay
import java.io.File

class AnalysisEngine {

    suspend fun analyze(file: File): String {
        delay(2000)
        return if (file.length() > 10000)
            "Good timing. Let's reinforce finger placement."
        else
            "Try holding notes longer and keeping steady rhythm."
    }
}
