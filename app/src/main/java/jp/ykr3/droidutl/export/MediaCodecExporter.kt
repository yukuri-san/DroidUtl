package jp.ykr3.droidutl.export

import jp.ykr3.droidutl.core.Project
import java.io.File

/**
 * PLANNED (v0.2/v0.3): hardware export via MediaCodec + MediaMuxer.
 *
 * Plan:
 *  - Render each frame with the OpenGL compositor into an encoder input
 *    Surface (GPU -> encoder, no CPU copy), H.264 (later H.265) hardware encode.
 *  - Audio: mix dialogue/BGM/SE on the native side (Oboe/AAudio engine's
 *    offline renderer), encode AAC via MediaCodec.
 *  - Run inside a foreground service with a progress notification so long
 *    exports survive screen-off / app switching.
 *  - FFmpeg (native, arm64-v8a + x86_64 builds) is the fallback for formats
 *    and filters MediaCodec cannot handle — see DESIGN.md. NOT in v0.1.
 *
 * v0.1 ships no export; this stub reports that honestly instead of faking it.
 */
class MediaCodecExporter : VideoExporter {
    override suspend fun export(
        project: Project,
        settings: ExportSettings,
        output: File,
        onProgress: (Float) -> Unit
    ): ExportResult {
        return ExportResult.Failure("書き出しは未実装です（MediaCodec書き出しは v0.2 以降で実装予定）")
    }
}
