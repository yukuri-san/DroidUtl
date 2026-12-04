package jp.ykr3.droidutl.renderer

import jp.ykr3.droidutl.core.Project

/**
 * PLANNED (v0.3+): OpenGL ES 3 renderer for the preview.
 *
 * Why: on the baseline device (Snapdragon 695 / Adreno 619) GPU compositing
 * with shader-based effects is the only way to preview complex AviUtl-style
 * stacks in real time. It will render into a SurfaceView/TextureView, take
 * the same [DrawCommand] frame model (extended with textured quads and
 * shader effect passes), and share its compositor with the export pipeline.
 *
 * TODO(renderer-gl):
 *  - EGL context management + render thread
 *  - Texture cache for images / decoded video frames (MediaCodec -> SurfaceTexture)
 *  - Shader library: colour correction, blur, glow, border (AviUtl effect equivalents)
 *  - Must ship native code for arm64-v8a and x86_64 ONLY (see DESIGN.md)
 *
 * This stub intentionally does nothing yet — v0.1 uses [ComposeFrameRenderer].
 */
class GlFrameRenderer : FrameRenderer {
    override fun buildFrame(project: Project, timeMs: Long): List<DrawCommand> {
        throw NotImplementedError("OpenGL ES renderer is planned for v0.3+, see DESIGN.md")
    }
}
