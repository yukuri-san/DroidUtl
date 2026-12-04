package jp.ykr3.droidutl.core

/**
 * Visual state of an item at one moment, mirroring AviUtl's parameters.
 * Coordinates are in project (composition) pixels, with (0,0) at the centre
 * of the frame — the same convention AviUtl uses.
 */
data class TransformState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotationDeg: Float = 0f,
    /** 0 = transparent, 1 = fully opaque. */
    val opacity: Float = 1f
) {
    fun lerp(other: TransformState, fraction: Float): TransformState {
        fun f(a: Float, b: Float) = a + (b - a) * fraction
        return TransformState(
            x = f(x, other.x),
            y = f(y, other.y),
            z = f(z, other.z),
            scaleX = f(scaleX, other.scaleX),
            scaleY = f(scaleY, other.scaleY),
            rotationDeg = f(rotationDeg, other.rotationDeg),
            opacity = f(opacity, other.opacity)
        )
    }

    companion object {
        val IDENTITY = TransformState()
    }
}
