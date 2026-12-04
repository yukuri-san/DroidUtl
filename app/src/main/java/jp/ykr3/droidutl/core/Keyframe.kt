package jp.ykr3.droidutl.core

/**
 * One keyframe (AviUtl's 中間点). [easingToNext] is the movement type used
 * when travelling from this keyframe to the following one.
 */
data class Keyframe(
    /** Absolute time within the owning item, in milliseconds. */
    val timeMs: Long,
    val transform: TransformState,
    val easingToNext: EasingType = EasingType.LINEAR
)
