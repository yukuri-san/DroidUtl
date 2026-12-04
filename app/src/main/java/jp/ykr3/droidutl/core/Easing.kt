package jp.ykr3.droidutl.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Easing (AviUtl-style "移動方式") applied between a keyframe and the next one.
 * [apply] maps a linear fraction t in [0,1] to an eased fraction.
 */
enum class EasingType(val label: String) {
    LINEAR("直線移動"),
    EASE_IN("加速"),
    EASE_OUT("減速"),
    EASE_IN_OUT("加減速"),
    SMOOTH("滑らか"),
    BACK("バック"),
    BOUNCE("バウンス");

    fun apply(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        // Native-first: libdroidutl_core does this maths per frame when present.
        NativeBridge.easeOrNull(this, x)?.let { return it }
        return applyKotlin(x)
    }

    /** Pure Kotlin fallback, identical maths to the C++ implementation. */
    fun applyKotlin(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return when (this) {
            LINEAR -> x
            EASE_IN -> x * x * x
            EASE_OUT -> 1f - (1f - x).pow(3)
            EASE_IN_OUT ->
                if (x < 0.5f) 4f * x * x * x
                else 1f - (-2f * x + 2f).pow(3) / 2f
            SMOOTH -> x * x * (3f - 2f * x) // smoothstep
            BACK -> {
                val c1 = 1.70158f
                val c3 = c1 + 1f
                1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)
            }
            BOUNCE -> bounceOut(x)
        }
    }

    private fun bounceOut(x: Float): Float {
        val n1 = 7.5625f
        val d1 = 2.75f
        return when {
            x < 1f / d1 -> n1 * x * x
            x < 2f / d1 -> {
                val y = x - 1.5f / d1
                n1 * y * y + 0.75f
            }
            x < 2.5f / d1 -> {
                val y = x - 2.25f / d1
                n1 * y * y + 0.9375f
            }
            else -> {
                val y = x - 2.625f / d1
                n1 * y * y + 0.984375f
            }
        }
    }

    companion object {
        fun fromName(name: String?): EasingType =
            entries.firstOrNull { it.name == name } ?: LINEAR
    }
}

/** Sine-based helper kept for future easing variants. */
internal fun sineInOut(t: Float): Float = (-(cos(PI * t) - 1.0) / 2.0).toFloat()
internal fun sqrtOut(t: Float): Float = sqrt(t.toDouble()).toFloat()
internal fun sinOut(t: Float): Float = sin(t * PI / 2.0).toFloat()
