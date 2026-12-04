package jp.ykr3.droidutl.core

enum class ItemType { TEXT, IMAGE, COLOR }

/**
 * A clip on the timeline. Keyframe times are relative to [startMs].
 * [transformAt] returns null when [timeMs] is outside the item's span.
 */
data class TimelineItem(
    val id: String,
    val type: ItemType,
    val startMs: Long,
    val durationMs: Long,
    /** Displayed text for TEXT items. */
    val text: String = "",
    /** ARGB colour for COLOR items; also used as placeholder colour for IMAGE. */
    val colorArgb: Int = 0xFF3F51B5.toInt(),
    /** Source path/URI for IMAGE items (rendering arrives with the media pipeline). */
    val imagePath: String? = null,
    /** Base (non-animated) transform, used when there are no keyframes. */
    val baseTransform: TransformState = TransformState.IDENTITY,
    val keyframes: List<Keyframe> = emptyList()
) {
    val endMs: Long get() = startMs + durationMs

    fun contains(timeMs: Long): Boolean = timeMs in startMs until endMs || (durationMs > 0 && timeMs == endMs)

    fun transformAt(timeMs: Long): TransformState? {
        if (!contains(timeMs)) return null
        if (keyframes.isEmpty()) return baseTransform
        val local = timeMs - startMs
        val sorted = keyframes.sortedBy { it.timeMs }
        if (local <= sorted.first().timeMs) return sorted.first().transform
        if (local >= sorted.last().timeMs) return sorted.last().transform
        val idx = sorted.indexOfLast { it.timeMs <= local }
        val from = sorted[idx]
        val to = sorted[idx + 1]
        val span = (to.timeMs - from.timeMs).coerceAtLeast(1)
        val raw = (local - from.timeMs).toFloat() / span.toFloat()
        val eased = from.easingToNext.apply(raw)
        return from.transform.lerp(to.transform, eased)
    }
}
