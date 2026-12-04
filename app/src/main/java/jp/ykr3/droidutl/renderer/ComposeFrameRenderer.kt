package jp.ykr3.droidutl.renderer

import jp.ykr3.droidutl.core.ItemType
import jp.ykr3.droidutl.core.Project

/**
 * v0.1 renderer: computes the draw list that the editor's Compose Canvas
 * executes. Pure logic, no Android UI dependency, so the OpenGL backend can
 * reuse the same frame model later.
 */
class ComposeFrameRenderer : FrameRenderer {
    override fun buildFrame(project: Project, timeMs: Long): List<DrawCommand> {
        val commands = mutableListOf<DrawCommand>()
        // Layers are stored top-first; draw bottom layer first.
        for (layer in project.layers.asReversed()) {
            if (!layer.visible) continue
            for (item in layer.items) {
                val transform = item.transformAt(timeMs) ?: continue
                commands += when (item.type) {
                    ItemType.COLOR -> DrawCommand.FillRect(
                        colorArgb = item.colorArgb,
                        transform = transform,
                        widthPx = if (item.keyframes.isEmpty() && item.baseTransform == jp.ykr3.droidutl.core.TransformState.IDENTITY)
                            null else 640f,
                        heightPx = if (item.keyframes.isEmpty() && item.baseTransform == jp.ykr3.droidutl.core.TransformState.IDENTITY)
                            null else 360f
                    )
                    ItemType.TEXT -> DrawCommand.DrawText(
                        text = item.text,
                        colorArgb = 0xFFFFFFFF.toInt(),
                        transform = transform
                    )
                    ItemType.IMAGE -> DrawCommand.DrawImagePlaceholder(
                        imagePath = item.imagePath,
                        colorArgb = item.colorArgb,
                        transform = transform
                    )
                }
            }
        }
        return commands
    }
}
