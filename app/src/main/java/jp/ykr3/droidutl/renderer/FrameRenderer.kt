package jp.ykr3.droidutl.renderer

import jp.ykr3.droidutl.core.Project
import jp.ykr3.droidutl.core.TransformState

/**
 * What to draw for one frame, in project coordinates.
 * Renderers turn a [Project] + time into a list of [DrawCommand]s; a surface
 * backend (Compose Canvas today, OpenGL ES later) executes them.
 */
sealed interface DrawCommand {
    val transform: TransformState

    data class FillRect(
        val colorArgb: Int,
        override val transform: TransformState,
        /** Size in project pixels; null = fill the whole frame (background). */
        val widthPx: Float? = null,
        val heightPx: Float? = null
    ) : DrawCommand

    data class DrawText(
        val text: String,
        val colorArgb: Int,
        override val transform: TransformState
    ) : DrawCommand

    data class DrawImagePlaceholder(
        val imagePath: String?,
        val colorArgb: Int,
        override val transform: TransformState,
        val widthPx: Float = 480f,
        val heightPx: Float = 270f
    ) : DrawCommand
}

interface FrameRenderer {
    /** Build the draw list for [timeMs]. Layers are returned bottom-first. */
    fun buildFrame(project: Project, timeMs: Long): List<DrawCommand>
}
