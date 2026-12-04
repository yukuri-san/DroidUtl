package jp.ykr3.droidutl.core

import java.util.UUID

data class Project(
    val name: String = "Untitled",
    val width: Int = 1280,
    val height: Int = 720,
    val fps: Int = 30,
    val durationMs: Long = 10_000,
    val layers: List<Layer> = emptyList()
) {
    fun findItem(itemId: String): TimelineItem? =
        layers.firstNotNullOfOrNull { it.itemById(itemId) }

    fun layerOf(itemId: String): Layer? =
        layers.firstOrNull { it.itemById(itemId) != null }

    fun mapItem(itemId: String, transform: (TimelineItem) -> TimelineItem): Project =
        copy(layers = layers.map { layer ->
            layer.copy(items = layer.items.map { if (it.id == itemId) transform(it) else it })
        })

    fun addItem(layerId: String, item: TimelineItem): Project =
        copy(layers = layers.map { layer ->
            if (layer.id == layerId) layer.copy(items = layer.items + item) else layer
        })

    companion object {
        fun newId(): String = UUID.randomUUID().toString().take(8)

        /** Sample project so a fresh install opens with something moving. */
        fun sample(): Project {
            val bg = TimelineItem(
                id = newId(),
                type = ItemType.COLOR,
                startMs = 0,
                durationMs = 10_000,
                colorArgb = 0xFF10243E.toInt()
            )
            val title = TimelineItem(
                id = newId(),
                type = ItemType.TEXT,
                startMs = 0,
                durationMs = 10_000,
                text = "DroidUtl",
                baseTransform = TransformState(scaleX = 3f, scaleY = 3f),
                keyframes = listOf(
                    Keyframe(
                        0,
                        TransformState(x = -260f, opacity = 0f, scaleX = 3f, scaleY = 3f),
                        EasingType.EASE_OUT
                    ),
                    Keyframe(
                        1200,
                        TransformState(x = 0f, opacity = 1f, scaleX = 3f, scaleY = 3f),
                        EasingType.EASE_IN_OUT
                    ),
                    Keyframe(
                        5000,
                        TransformState(x = 0f, y = -40f, opacity = 1f, scaleX = 3f, scaleY = 3f),
                        EasingType.BOUNCE
                    ),
                    Keyframe(
                        7000,
                        TransformState(x = 120f, y = 0f, opacity = 1f, scaleX = 3f, scaleY = 3f),
                        EasingType.LINEAR
                    )
                )
            )
            val imagePlaceholder = TimelineItem(
                id = newId(),
                type = ItemType.IMAGE,
                startMs = 2000,
                durationMs = 6000,
                colorArgb = 0xFF607D8B.toInt(),
                imagePath = null,
                baseTransform = TransformState(x = -320f, y = 140f, scaleX = 0.6f, scaleY = 0.6f)
            )
            return Project(
                name = "Sample",
                layers = listOf(
                    Layer(newId(), "Layer 1", items = listOf(title)),
                    Layer(newId(), "Layer 2", items = listOf(imagePlaceholder)),
                    Layer(newId(), "Layer 3", items = listOf(bg))
                )
            )
        }
    }
}
