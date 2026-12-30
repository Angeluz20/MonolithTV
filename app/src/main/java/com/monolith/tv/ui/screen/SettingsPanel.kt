package com.monolith.tv.ui.screen

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.monolith.tv.R
import com.monolith.tv.data.CardStyle
import com.monolith.tv.data.GridMode
import com.monolith.tv.data.LauncherApp
import com.monolith.tv.data.LauncherSettings
import com.monolith.tv.data.MAX_APPS
import com.monolith.tv.data.ThemePreset

data class PanelActions(
    val onGridMode: (GridMode) -> Unit,
    val onLabels: (Boolean) -> Unit,
    val onTheme: (ThemePreset) -> Unit,
    val onToggleApp: (String) -> Unit,
    val onCardStyle: (CardStyle) -> Unit,
)

@Composable
fun SettingsPanel(
    isOpen: () -> Boolean,
    settings: LauncherSettings,
    installed: List<LauncherApp>,
    selected: Set<String>,
    actions: PanelActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    SidePanel(isOpen, stringResource(R.string.settings), Unit, modifier) { first ->
        item { Heading(stringResource(R.string.grid_mode)) }
        item {
            Option(
                label = stringResource(R.string.grid_large),
                selected = settings.gridMode == GridMode.LARGE,
                modifier = Modifier.focusRequester(first),
            ) { actions.onGridMode(GridMode.LARGE) }
        }
        item {
            Option(stringResource(R.string.grid_compact), settings.gridMode == GridMode.COMPACT) {
                actions.onGridMode(GridMode.COMPACT)
            }
        }
        item { Heading(stringResource(R.string.card_style)) }
        item {
            Option(stringResource(R.string.style_icon), settings.cardStyle == CardStyle.ICON) {
                actions.onCardStyle(CardStyle.ICON)
            }
        }
        item {
            Option(stringResource(R.string.style_banner), settings.cardStyle == CardStyle.BANNER) {
                actions.onCardStyle(CardStyle.BANNER)
            }
        }
        item { Heading(stringResource(R.string.labels)) }
        item {
            Option(
                stringResource(if (settings.showAppLabels) R.string.shown else R.string.hidden),
                settings.showAppLabels,
            ) { actions.onLabels(!settings.showAppLabels) }
        }
        item { Heading(stringResource(R.string.theme)) }
        items(ThemePreset.entries) { preset ->
            val name = when (preset) {
                ThemePreset.OLED_BLACK -> R.string.theme_oled
                ThemePreset.GRAPHITE -> R.string.theme_graphite
                ThemePreset.NIGHT_BLUE -> R.string.theme_blue
            }
            Option(stringResource(name), settings.themePreset == preset) { actions.onTheme(preset) }
        }
        item {
            Option(stringResource(R.string.system_settings), false) {
                runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }
        }
        item { Heading(stringResource(R.string.apps_on_screen, selected.size, MAX_APPS)) }
        items(installed, key = { it.packageName }) { app ->
            Option(app.label, app.packageName in selected) { actions.onToggleApp(app.packageName) }
        }
    }
}
