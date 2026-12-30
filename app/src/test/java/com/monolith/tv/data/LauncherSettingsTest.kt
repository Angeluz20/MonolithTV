package com.monolith.tv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LauncherSettingsTest {
    private val installed = (1..15).map { "app$it" }

    @Test
    fun `without a choice the first twelve are shown`() {
        assertEquals(installed.take(12), selectedPackages(installed, null))
    }

    @Test
    fun `a thirteenth app is not added`() {
        assertEquals(installed.take(12).toSet(), toggleChosen(installed, null, "app13"))
    }

    @Test
    fun `removing one app frees a place`() {
        val without = toggleChosen(installed, null, "app1")

        assertEquals(11, without.size)
        assertEquals(12, toggleChosen(installed, without, "app13").size)
    }

    @Test
    fun `card colors stay near the icon hue without copying it`() {
        val red = 0xFFFF0000.toInt()
        val colors = cardColors(red, focused = false)

        assertEquals(342f, hueAndSaturation(colors.start).first, 2f)
        assertEquals(32f, hueAndSaturation(colors.end).first, 2f)
        assertNotEquals(red, colors.start)
        assertNotEquals(colors, cardColors(red, focused = true))
    }

    @Test
    fun `colorless icons get a slate card`() {
        val colors = cardColors(0xFF808080.toInt(), focused = false)

        assertEquals(210f, hueAndSaturation(colors.start).first, 2f)
    }

    @Test
    fun `saved order comes first and new apps go last`() {
        assertEquals(listOf("c", "a", "b"), orderedPackages(listOf("a", "b", "c"), listOf("c", "a")))
    }

    @Test
    fun `moving swaps with the neighbour and stops at the edges`() {
        val apps = listOf("a", "b", "c")

        assertEquals(listOf("b", "a", "c"), moved(apps, LauncherSettings(), "a", 1).order)
        assertEquals(LauncherSettings(), moved(apps, LauncherSettings(), "a", -1))
        assertEquals(listOf("c", "b", "a"), moved(apps, LauncherSettings(), "c", -2).order)
    }

    @Test
    fun `dominant color favours saturated pixels and ignores transparent ones`() {
        val red = 0xFFFF0000.toInt()
        val white = 0xFFFFFFFF.toInt()
        val invisibleBlue = 0x000000FF

        assertEquals(red, dominantColor(intArrayOf(red, white, invisibleBlue)))
        assertEquals(0xFF3A3A44.toInt(), dominantColor(intArrayOf(white)))
    }
}
