package com.monolith.tv.ui.screen

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private const val GLOW_ALPHA = 0.22f
private const val GLOW_MS = 300
private const val SETTLE_MS = 220L
private const val MASK_WIDTH = 96
private const val MASK_HEIGHT = 54

@Composable
fun AmbientBackground(base: Color, glow: () -> Color, modifier: Modifier = Modifier) {
    val target = glow()
    var settled by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        delay(SETTLE_MS)
        settled = target
    }
    val color = animateColorAsState(settled, tween(GLOW_MS), label = "glow")
    val mask = remember { glowMask() }

    Box(
        modifier = modifier.fillMaxSize().drawBehind {
            drawRect(base)
            val tint = color.value
            if (tint.alpha > 0f) {
                drawImage(
                    image = mask,
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                    alpha = GLOW_ALPHA * tint.alpha,
                    colorFilter = ColorFilter.tint(tint.copy(alpha = 1f)),
                )
            }
        },
    )
}

private fun glowMask(): ImageBitmap {
    val bitmap = Bitmap.createBitmap(MASK_WIDTH, MASK_HEIGHT, Bitmap.Config.ARGB_8888)
    val paint = Paint().apply {
        shader = RadialGradient(
            MASK_WIDTH / 2f,
            MASK_HEIGHT * 0.6f,
            MASK_WIDTH * 0.6f,
            android.graphics.Color.WHITE,
            android.graphics.Color.TRANSPARENT,
            Shader.TileMode.CLAMP,
        )
    }
    Canvas(bitmap).drawPaint(paint)
    return bitmap.asImageBitmap()
}
