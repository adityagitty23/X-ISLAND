package com.xisland.app.pet

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

internal enum class PetFinish { FLAT_DARK, DOT_MATRIX, FROSTED, PAPER_FIBER, LIQUID_RIM, FROSTED_GRAIN, FLAT_MONO, JELLY, CEL }
internal fun finishFor(theme: PetTheme) = when (theme) {
    PetTheme.AMOLED -> PetFinish.FLAT_DARK
    PetTheme.NOTHING -> PetFinish.DOT_MATRIX
    PetTheme.GLASS -> PetFinish.FROSTED
    PetTheme.PAPER -> PetFinish.PAPER_FIBER
    PetTheme.LIQUID -> PetFinish.LIQUID_RIM
    PetTheme.HYBRID -> PetFinish.FROSTED_GRAIN
    PetTheme.MONO -> PetFinish.FLAT_MONO
    PetTheme.PASTEL -> PetFinish.JELLY
    PetTheme.ANIME -> PetFinish.CEL
}

internal data class PetOutline(val color: Int, val width: Float)

internal fun themeBodyOutline(theme: PetTheme): PetOutline? = when (theme) {
    PetTheme.PAPER -> PetOutline(0xFFFFF1D8.toInt(), 4f)
    PetTheme.MONO -> PetOutline(0xFF222222.toInt(), 2.2f)
    else -> null
}

internal fun PetAppearance.bodyOutline(): PetOutline? =
    outline?.let { PetOutline(it, 2.3f) } ?: if (themeOutline) when (mochiMaterial) {
        MochiMaterial.THEME -> themeBodyOutline(body)
        MochiMaterial.LIQUID -> null
        MochiMaterial.COMIC -> PetOutline(0xFFFFF1D8.toInt(), 4.4f)
    } else null

internal fun mixRgb(color: Int, toward: Int, amount: Float): Int {
    fun mix(shift: Int): Int {
        val a = color ushr shift and 255
        val b = toward ushr shift and 255
        return (a + (b - a) * amount.coerceIn(0f, 1f)).roundToInt()
    }
    return (color and 0xFF000000.toInt()) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
}

internal fun contrastRatio(a: Int, b: Int): Double {
    fun luminance(c: Int): Double {
        fun at(shift: Int): Double {
            val s = (c ushr shift and 255) / 255.0
            return if (s <= .04045) s / 12.92 else ((s + .055) / 1.055).pow(2.4)
        }
        return .2126 * at(16) + .7152 * at(8) + .0722 * at(0)
    }
    val aa = luminance(a)
    val bb = luminance(b)
    return (max(aa, bb) + .05) / (min(aa, bb) + .05)
}

internal fun readableInk(requested: Int, body: Int): Int {
    if (contrastRatio(requested, body) >= 4.5) return requested
    val dark = 0xFF000000.toInt()
    val light = 0xFFFFFFFF.toInt()
    val target = if (contrastRatio(light, body) >= contrastRatio(dark, body)) light else dark
    var lo = 0f
    var hi = 1f
    repeat(10) {
        val mid = (lo + hi) / 2f
        if (contrastRatio(mixRgb(requested, target, mid), body) >= 4.5) hi = mid else lo = mid
    }
    val candidate = mixRgb(requested, target, hi)
    return if (contrastRatio(candidate, body) >= 4.5) candidate else target
}
