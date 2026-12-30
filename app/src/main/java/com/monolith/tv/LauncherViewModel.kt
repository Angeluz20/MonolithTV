package com.monolith.tv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monolith.tv.data.CardStyle
import com.monolith.tv.data.GridMode
import com.monolith.tv.data.InputRepository
import com.monolith.tv.data.LauncherApp
import com.monolith.tv.data.LauncherRepository
import com.monolith.tv.data.LauncherSettings
import com.monolith.tv.data.SettingsRepository
import com.monolith.tv.data.ThemePreset
import com.monolith.tv.data.TvSource
import com.monolith.tv.data.moved
import com.monolith.tv.data.orderedPackages
import com.monolith.tv.data.selectedPackages
import com.monolith.tv.data.toggleChosen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Panel { NONE, SETTINGS, INPUTS }

data class LauncherUiState(
    val loading: Boolean = true,
    val settings: LauncherSettings = LauncherSettings(),
    val apps: List<LauncherApp> = emptyList(),
    val installed: List<LauncherApp> = emptyList(),
    val panel: Panel = Panel.NONE,
    val sources: List<TvSource> = emptyList(),
    val moving: String? = null,
) {
    val panelOpen get() = panel != Panel.NONE
}

private data class Overlay(
    val panel: Panel = Panel.NONE,
    val sources: List<TvSource> = emptyList(),
    val moving: String? = null,
)

class LauncherViewModel(
    private val launcher: LauncherRepository,
    private val preferences: SettingsRepository,
    private val inputs: InputRepository,
) : ViewModel() {
    private val installed = MutableStateFlow<List<LauncherApp>?>(null)
    private val overlay = MutableStateFlow(Overlay())

    val uiState: StateFlow<LauncherUiState> =
        combine(preferences.settings, installed, overlay) { settings, apps, over ->
            val all = apps.orEmpty()
            val byPackage = all.associateBy { it.packageName }
            val ordered = orderedPackages(all.map { it.packageName }, settings.order)
            LauncherUiState(
                loading = apps == null,
                settings = settings,
                apps = selectedPackages(ordered, settings.chosen).mapNotNull(byPackage::get),
                installed = all,
                panel = over.panel,
                sources = over.sources,
                moving = over.moving,
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, LauncherUiState())

    fun refresh() {
        viewModelScope.launch { installed.value = launcher.apps() }
    }

    fun launch(app: LauncherApp): Boolean = launcher.launch(app)

    fun openSettings() = overlay.update { it.copy(panel = Panel.SETTINGS, moving = null) }

    fun openInputs() {
        overlay.update { it.copy(panel = Panel.INPUTS, moving = null) }
        viewModelScope.launch {
            val sources = inputs.sources()
            overlay.update { it.copy(sources = sources) }
        }
    }

    fun openSource(source: TvSource): Boolean {
        closeOverlay()
        return inputs.open(source)
    }

    fun closeOverlay() = overlay.update { it.copy(panel = Panel.NONE, moving = null) }

    fun startMove(packageName: String) = overlay.update { it.copy(moving = packageName) }

    fun move(delta: Int) {
        val packageName = overlay.value.moving ?: return
        val all = installedPackages()
        change { moved(all, it, packageName, delta) }
    }

    fun setGridMode(mode: GridMode) = change { it.copy(gridMode = mode) }

    fun setShowLabels(show: Boolean) = change { it.copy(showAppLabels = show) }

    fun setTheme(theme: ThemePreset) = change { it.copy(themePreset = theme) }

    fun setCardStyle(style: CardStyle) = change { it.copy(cardStyle = style) }

    fun toggleApp(packageName: String) {
        val all = installedPackages()
        change { it.copy(chosen = toggleChosen(orderedPackages(all, it.order), it.chosen, packageName)) }
    }

    private fun installedPackages() = installed.value.orEmpty().map { it.packageName }

    private fun change(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { preferences.update(transform) }
    }
}
