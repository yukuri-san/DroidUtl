package jp.ykr3.droidutl.export

import jp.ykr3.droidutl.core.Project
import java.io.File

data class ExportSettings(
    val width: Int = 1280,
    val height: Int = 720,
    val fps: Int = 30,
    val videoBitrateBps: Int = 8_000_000,
    val audioBitrateBps: Int = 192_000
)

sealed interface ExportResult {
    data class Success(val file: File) : ExportResult
    data class Failure(val message: String) : ExportResult
}

/**
 * Video export pipeline. The editor UI depends only on this interface;
 * implementations render frames with the shared compositor and encode them.
 */
interface VideoExporter {
    suspend fun export(
        project: Project,
        settings: ExportSettings,
        output: File,
        onProgress: (fraction: Float) -> Unit
    ): ExportResult
}
