package com.monolith.tv.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.monolith.tv.ui.theme.FieldFill
import com.monolith.tv.ui.theme.FieldFocused
import com.monolith.tv.ui.theme.PanelBottom
import com.monolith.tv.ui.theme.PanelMiddle
import com.monolith.tv.ui.theme.PanelTop
import com.monolith.tv.ui.theme.Paper

private val PanelBrush = Brush.verticalGradient(listOf(PanelTop, PanelMiddle, PanelBottom))
private val FieldBrush = SolidColor(FieldFill)
private val FieldFocusedBrush = SolidColor(FieldFocused)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SidePanel(
    isOpen: () -> Boolean,
    title: String,
    focusKey: Any,
    modifier: Modifier = Modifier,
    content: LazyListScope.(first: FocusRequester) -> Unit,
) {
    val first = remember { FocusRequester() }

    LaunchedEffect(focusKey) {
        withFrameNanos {}
        runCatching { first.requestFocus() }
    }

    LazyColumn(
        modifier = modifier
            .width(340.dp)
            .fillMaxHeight()
            .background(PanelBrush)
            .focusProperties { exit = { if (isOpen()) FocusRequester.Cancel else FocusRequester.Default } }
            .focusGroup()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(top = 32.dp),
            )
        }
        content(first)
        item { Heading("", Modifier.padding(bottom = 24.dp)) }
    }
}

@Composable
fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 12.dp),
    )
}

@Composable
fun Option(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    detail: String? = null,
    onClick: () -> Unit,
) {
    FocusableBox(
        shape = RectangleShape,
        onClick = onClick,
        focusedScale = 1.02f,
        fill = FieldBrush,
        focusedFill = FieldFocusedBrush,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(if (selected) Paper else Color.Transparent))
            Text(label, maxLines = 1, modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 11.dp))
            detail?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 14.dp),
                )
            }
            if (selected) Text("✓", modifier = Modifier.padding(end = 14.dp))
        }
    }
}
