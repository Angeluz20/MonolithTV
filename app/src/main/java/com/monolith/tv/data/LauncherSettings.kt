package com.monolith.tv.data

const val MAX_APPS = 12

enum class GridMode(val columns: Int) { LARGE(4), COMPACT(6) }

enum class CardStyle { ICON, BANNER }

enum class ThemePreset { OLED_BLACK, GRAPHITE, NIGHT_BLUE }

data class LauncherSettings(
    val gridMode: GridMode = GridMode.LARGE,
    val showAppLabels: Boolean = true,
    val themePreset: ThemePreset = ThemePreset.OLED_BLACK,
    val chosen: Set<String>? = null,
    val cardStyle: CardStyle = CardStyle.ICON,
    val order: List<String> = emptyList(),
)

fun selectedPackages(installed: List<String>, chosen: Set<String>?): List<String> =
    (if (chosen == null) installed else installed.filter { it in chosen }).take(MAX_APPS)

fun toggleChosen(installed: List<String>, chosen: Set<String>?, packageName: String): Set<String> {
    val current = selectedPackages(installed, chosen).toSet()
    return when {
        packageName in current -> current - packageName
        current.size >= MAX_APPS -> current
        else -> current + packageName
    }
}

fun orderedPackages(installed: List<String>, order: List<String>): List<String> {
    val position = order.withIndex().associate { it.value to it.index }
    return installed.sortedBy { position[it] ?: Int.MAX_VALUE }
}

fun moved(installed: List<String>, settings: LauncherSettings, packageName: String, delta: Int): LauncherSettings {
    val ordered = orderedPackages(installed, settings.order)
    val shown = selectedPackages(ordered, settings.chosen)
    val from = shown.indexOf(packageName)
    val to = from + delta
    if (from < 0 || to !in shown.indices) return settings
    val other = shown[to]
    return settings.copy(
        order = ordered.map {
            when (it) {
                packageName -> other
                other -> packageName
                else -> it
            }
        },
    )
}
