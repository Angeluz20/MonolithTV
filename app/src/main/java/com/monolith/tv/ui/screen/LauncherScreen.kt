package com.monolith.tv.ui.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.monolith.tv.LauncherViewModel
import com.monolith.tv.Panel
import com.monolith.tv.R
import com.monolith.tv.ui.theme.MonolithTheme
import com.monolith.tv.ui.theme.Scrim
import com.monolith.tv.ui.theme.background

private const val FOCUS_ATTEMPTS = 10

@Composable
fun LauncherScreen(viewModel: LauncherViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val settingsFocus = remember { FocusRequester() }
    val requesters = remember { HashMap<String, FocusRequester>() }
    val requester = remember { { key: String -> requesters.getOrPut(key) { FocusRequester() } } }
    var lastFocused by rememberSaveable { mutableStateOf<String?>(null) }
    var focused by remember { mutableStateOf<String?>(null) }
    val glow = remember { mutableStateOf(Color.Transparent) }
    val target = {
        state.apps.firstOrNull { it.packageName == lastFocused } ?: state.apps.firstOrNull()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    BackHandler { viewModel.closeOverlay() }

    LaunchedEffect(state.panelOpen, state.loading, state.apps.map { it.packageName }, state.settings.gridMode) {
        if (state.panelOpen) focused = null
        if (state.panelOpen || state.loading) return@LaunchedEffect
        val wanted = target()?.packageName
        for (attempt in 1..FOCUS_ATTEMPTS) {
            withFrameNanos {}
            runCatching { (wanted?.let(requester) ?: settingsFocus).requestFocus() }
            if (wanted == null || focused == wanted) break
        }
    }

    MonolithTheme(state.settings.themePreset) {
        Box(modifier = modifier.fillMaxSize()) {
            AmbientBackground(state.settings.themePreset.background, { glow.value })
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 27.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TopBar(
                    settingsFocus = settingsFocus,
                    below = { target()?.let { requester(it.packageName) } ?: FocusRequester.Default },
                    enabled = !state.panelOpen,
                    onInputs = viewModel::openInputs,
                    onSettings = viewModel::openSettings,
                    onSettingsFocused = {
                        focused = null
                        glow.value = Color.Transparent
                    },
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (!state.loading && state.apps.isEmpty()) {
                        Text(stringResource(R.string.no_apps))
                    } else {
                        AppGrid(
                            apps = state.apps,
                            mode = state.settings.gridMode,
                            showLabels = state.settings.showAppLabels,
                            style = state.settings.cardStyle,
                            enabled = !state.panelOpen,
                            requester = requester,
                            above = settingsFocus,
                            onFocused = {
                                if (!state.panelOpen) {
                                    focused = it.packageName
                                    lastFocused = it.packageName
                                    glow.value = Color(it.color)
                                }
                            },
                            moving = state.moving,
                            onStartMove = {
                                lastFocused = it.packageName
                                viewModel.startMove(it.packageName)
                            },
                            onMove = viewModel::move,
                            onEndMove = viewModel::closeOverlay,
                            onOpen = {
                                if (!viewModel.launch(it)) {
                                    Toast.makeText(context, R.string.cannot_open, Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                }
            }
            if (state.moving != null) {
                Text(
                    stringResource(R.string.move_hint),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
                )
            }
            AnimatedVisibility(state.panelOpen, enter = fadeIn(), exit = fadeOut()) {
                Box(modifier = Modifier.fillMaxSize().background(Scrim))
            }
            AnimatedVisibility(
                visible = state.panel == Panel.SETTINGS,
                enter = slideInHorizontally { it },
                exit = slideOutHorizontally { it },
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                SettingsPanel(
                    isOpen = { state.panel == Panel.SETTINGS },
                    settings = state.settings,
                    installed = state.installed,
                    selected = state.apps.map { it.packageName }.toSet(),
                    actions = PanelActions(
                        onGridMode = viewModel::setGridMode,
                        onLabels = viewModel::setShowLabels,
                        onTheme = viewModel::setTheme,
                        onToggleApp = viewModel::toggleApp,
                        onCardStyle = viewModel::setCardStyle,
                    ),
                )
            }
            AnimatedVisibility(
                visible = state.panel == Panel.INPUTS,
                enter = slideInHorizontally { it },
                exit = slideOutHorizontally { it },
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                InputsPanel(
                    isOpen = { state.panel == Panel.INPUTS },
                    sources = state.sources,
                    onOpen = {
                        if (!viewModel.openSource(it)) {
                            Toast.makeText(context, R.string.cannot_open, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onClose = viewModel::closeOverlay,
                )
            }
        }
    }
}
