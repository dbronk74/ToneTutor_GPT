
package com.tonetutor.app.ui.overlay

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun FingerOverlay(show: Boolean) {

    if (!show) return

    val infinite = rememberInfiniteTransition()

    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1000),
            RepeatMode.Reverse
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {

        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val radius = 40f + pulse * 20f

        drawCircle(
            color = Color.Cyan.copy(alpha = 0.7f),
            radius = radius,
            center = center
        )
    }
}
