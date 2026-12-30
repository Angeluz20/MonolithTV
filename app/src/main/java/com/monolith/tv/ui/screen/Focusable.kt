package com.monolith.tv.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.monolith.tv.ui.theme.CardFill
import com.monolith.tv.ui.theme.CardFocused
import com.monolith.tv.ui.theme.FocusBorder

private const val SCALE_MS = 140
private val SELECT_KEYS = setOf(Key.DirectionCenter, Key.Enter, Key.NumPadEnter)

private class Press {
    var down = false
    var long = false
}

@Composable
fun FocusableBox(
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusedScale: Float = 1.07f,
    fill: Brush = SolidColor(CardFill),
    focusedFill: Brush = SolidColor(CardFocused),
    onFocused: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    borderColor: Color = FocusBorder,
    content: @Composable BoxScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (focused) focusedScale else 1f, tween(SCALE_MS), label = "scale")

    val press = remember { Press() }

    Box(
        modifier = modifier
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(if (focused) focusedFill else fill, shape)
            .border(2.dp, if (focused) borderColor else Color.Transparent, shape)
            .onPreviewKeyEvent { event ->
                if (onLongClick == null || event.key !in SELECT_KEYS) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyDown) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        press.down = true
                        press.long = false
                    } else if (press.down && !press.long) {
                        press.long = true
                        onLongClick()
                    }
                } else if (event.type == KeyEventType.KeyUp) {
                    if (press.down && !press.long) onClick()
                    press.down = false
                }
                true
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
