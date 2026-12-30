package com.monolith.tv.ui.screen

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.monolith.tv.R
import com.monolith.tv.data.SourceState
import com.monolith.tv.data.TvSource

@Composable
fun InputsPanel(
    isOpen: () -> Boolean,
    sources: List<TvSource>,
    onOpen: (TvSource) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SidePanel(isOpen, stringResource(R.string.inputs), sources.size, modifier) { first ->
        itemsIndexed(sources, key = { _, source -> source.id }) { index, source ->
            val detail = when (source.state) {
                SourceState.CONNECTED -> R.string.source_connected
                SourceState.STANDBY -> R.string.source_standby
                SourceState.DISCONNECTED -> R.string.source_disconnected
            }
            Option(
                label = source.label,
                selected = false,
                modifier = if (index == 0) Modifier.focusRequester(first) else Modifier,
                detail = if (source.passthrough) stringResource(detail) else null,
            ) { onOpen(source) }
        }
        item {
            Option(
                label = stringResource(R.string.back),
                selected = false,
                modifier = if (sources.isEmpty()) Modifier.focusRequester(first) else Modifier,
                onClick = onClose,
            )
        }
    }
}
