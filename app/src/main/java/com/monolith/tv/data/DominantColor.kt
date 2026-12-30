package com.monolith.tv.data

private const val OPAQUE = 0xFF shl 24
private const val MIN_ALPHA = 128
private const val NEUTRAL = 0x3A3A44

fun dominantColor(pixels: IntArray): Int {
    var red = 0L
    var green = 0L
    var blue = 0L
    var total = 0L
    for (pixel in pixels) {
        if (pixel ushr 24 < MIN_ALPHA) continue
        val r = pixel shr 16 and 0xFF
        val g = pixel shr 8 and 0xFF
        val b = pixel and 0xFF
        val weight = (maxOf(r, g, b) - minOf(r, g, b)).toLong()
        red += r * weight
        green += g * weight
        blue += b * weight
        total += weight
    }
    if (total == 0L) return OPAQUE or NEUTRAL
    return OPAQUE or ((red / total).toInt() shl 16) or ((green / total).toInt() shl 8) or (blue / total).toInt()
}

data class CardColors(val start: Int, val end: Int)

private const val NEUTRAL_HUE = 228f
private const val NEUTRAL_LIMIT = 0.18f
private const val NEUTRAL_SATURATION = 0.28f
private const val VIVID_SATURATION = 0.70f
private const val START_SHIFT = -18f
private const val END_SHIFT = 32f

fun cardColors(color: Int, focused: Boolean): CardColors {
    val (hue, saturation) = hueAndSaturation(color)
    val neutral = saturation < NEUTRAL_LIMIT
    val base = if (neutral) NEUTRAL_HUE else hue
    val strength = if (neutral) NEUTRAL_SATURATION else VIVID_SATURATION
    return CardColors(
        start = hsv(base + START_SHIFT, strength, if (focused) 0.72f else 0.52f),
        end = hsv(base + END_SHIFT, strength, if (focused) 0.44f else 0.26f),
    )
}

internal fun hueAndSaturation(color: Int): Pair<Float, Float> {
    val r = (color shr 16 and 0xFF) / 255f
    val g = (color shr 8 and 0xFF) / 255f
    val b = (color and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val delta = max - minOf(r, g, b)
    if (delta == 0f) return 0f to 0f
    val sector = when (max) {
        r -> (g - b) / delta
        g -> (b - r) / delta + 2f
        else -> (r - g) / delta + 4f
    }
    return (sector * 60f).mod(360f) to delta / max
}

private fun hsv(hue: Float, saturation: Float, value: Float): Int {
    fun channel(offset: Float): Int {
        val k = (offset + hue.mod(360f) / 60f).mod(6f)
        val level = value - value * saturation * minOf(k, 4f - k, 1f).coerceAtLeast(0f)
        return (level * 255f + 0.5f).toInt()
    }
    return OPAQUE or (channel(5f) shl 16) or (channel(3f) shl 8) or channel(1f)
}
