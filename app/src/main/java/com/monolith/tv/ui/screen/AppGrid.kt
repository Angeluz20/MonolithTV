package com.monolith.tv.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.monolith.tv.data.GridMode
import com.monolith.tv.data.LauncherApp
import com.monolith.tv.data.CardColors
import com.monolith.tv.data.CardStyle
import com.monolith.tv.data.cardColors
import com.monolith.tv.ui.theme.FocusBorder
import com.monolith.tv.ui.theme.MoveBorder

private val CardShape = RoundedCornerShape(16.dp)
private const val LARGE_RATIO = 2f
private const val COMPACT_RATIO = 1.5f
private const val BANNER_RATIO = 16f / 9f
private val IconShape = RoundedCornerShape(14.dp)

private fun gradient(colors: CardColors) = Brush.linearGradient(listOf(Color(colors.start), Color(colors.end)))

@Composable
fun AppGrid(
    apps: List<LauncherApp>,
    mode: GridMode,
    showLabels: Boolean,
    style: CardStyle,
    enabled: Boolean,
    requester: (String) -> FocusRequester,
    above: FocusRequester,
    onFocused: (LauncherApp) -> Unit,
    onOpen: (LauncherApp) -> Unit,
    moving: String?,
    onStartMove: (LauncherApp) -> Unit,
    onMove: (Int) -> Unit,
    onEndMove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val large = mode == GridMode.LARGE
    LazyVerticalGrid(
        columns = GridCells.Fixed(mode.columns),
        modifier = modifier.widthIn(max = 880.dp).onPreviewKeyEvent { event ->
            val delta = when (event.key) {
                Key.DirectionLeft -> -1
                Key.DirectionRight -> 1
                Key.DirectionUp -> -mode.columns
                Key.DirectionDown -> mode.columns
                else -> null
            }
            if (moving == null || delta == null) return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyDown) onMove(delta)
            true
        },
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(if (large) 14.dp else 24.dp),
    ) {
        itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val fill = remember(app.color) { gradient(cardColors(app.color, focused = false)) }
                val focusedFill = remember(app.color) { gradient(cardColors(app.color, focused = true)) }
                val banner = app.banner.takeIf { style == CardStyle.BANNER }
                FocusableBox(
                    shape = CardShape,
                    fill = fill,
                    focusedFill = focusedFill,
                    onClick = { if (moving == null) onOpen(app) else onEndMove() },
                    onLongClick = { onStartMove(app) },
                    borderColor = if (moving == app.packageName) MoveBorder else FocusBorder,
                    onFocused = { onFocused(app) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            when {
                                large -> LARGE_RATIO
                                style == CardStyle.BANNER -> BANNER_RATIO
                                else -> COMPACT_RATIO
                            },
                        )
                        .focusRequester(requester(app.packageName))
                        .focusProperties {
                            canFocus = enabled
                            if (index < mode.columns) up = above
                        },
                ) {
                    if (banner != null) {
                        Image(
                            banner,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CardShape),
                        )
                    } else {
                        app.icon?.let {
                            val iconSize = if (large) 64.dp else 52.dp
                            Image(it, contentDescription = app.label, modifier = Modifier.size(iconSize).clip(IconShape))
                        }
                    }
                }
                if (showLabels) {
                    Text(
                        app.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
