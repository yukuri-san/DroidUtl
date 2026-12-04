package jp.ykr3.droidutl.core

/**
 * One timeline layer (track). In a [Project], layers are ordered top-first:
 * index 0 is drawn last (on top), like AviUtl's Layer 1.
 */
data class Layer(
    val id: String,
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val items: List<TimelineItem> = emptyList()
) {
    fun itemById(itemId: String): TimelineItem? = items.firstOrNull { it.id == itemId }
}
