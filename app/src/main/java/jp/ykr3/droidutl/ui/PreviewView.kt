package jp.ykr3.droidutl.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import jp.ykr3.droidutl.core.Project
import jp.ykr3.droidutl.renderer.ComposeFrameRenderer
import jp.ykr3.droidutl.renderer.DrawCommand

/**
 * v0.1 preview: executes the [DrawCommand] list from [ComposeFrameRenderer]
 * on a Compose Canvas. Project coordinates are centre-origin (AviUtl style);
 * this view maps them onto the canvas. The OpenGL renderer will replace this
 * surface later without changing the frame model.
 */
@Composable
fun PreviewView(project: Project, timeMs: Long, modifier: Modifier = Modifier) {
    val renderer = remember { ComposeFrameRenderer() }
    val commands = remember(project, timeMs) { renderer.buildFrame(project, timeMs) }
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(project.width.toFloat() / project.height.toFloat())
            .background(Color.Black)
    ) {
        val unit = size.width / project.width // canvas px per project px
        drawRect(Color(0xFF111111))
        for (command in commands) {
            drawCommand(command, unit, textMeasurer)
        }
    }
}

private fun DrawScope.drawCommand(
    command: DrawCommand,
    unit: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val t = command.transform
    val cx = size.width / 2f
    val cy = size.height / 2f
    translate(cx + t.x * unit, cy + t.y * unit) {
        rotate(t.rotationDeg) {
            scale(t.scaleX, t.scaleY) {
                val alpha = t.opacity.coerceIn(0f, 1f)
                when (command) {
                    is DrawCommand.FillRect -> {
                        if (command.widthPx == null || command.heightPx == null) {
                            // Full-frame background: undo the translate by drawing in canvas space.
                            drawRect(
                                color = Color(command.colorArgb).copy(alpha = alpha),
                                topLeft = Offset(-(cx + t.x * unit), -(cy + t.y * unit)),
                                size = Size(size.width / t.scaleX.coerceAtLeast(0.001f), size.height / t.scaleY.coerceAtLeast(0.001f))
                            )
                        } else {
                            val w = command.widthPx * unit
                            val h = command.heightPx * unit
                            drawRect(
                                color = Color(command.colorArgb).copy(alpha = alpha),
                                topLeft = Offset(-w / 2f, -h / 2f),
                                size = Size(w, h)
                            )
                        }
                    }
                    is DrawCommand.DrawText -> {
                        val layout = textMeasurer.measure(
                            command.text,
                            TextStyle(
                                color = Color(command.colorArgb).copy(alpha = alpha),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        drawText(
                            layout,
                            topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f)
                        )
                    }
                    is DrawCommand.DrawImagePlaceholder -> {
                        val w = command.widthPx * unit
                        val h = command.heightPx * unit
                        drawRect(
                            color = Color(command.colorArgb).copy(alpha = alpha * 0.85f),
                            topLeft = Offset(-w / 2f, -h / 2f),
                            size = Size(w, h)
                        )
                        val label = textMeasurer.measure(
                            "IMAGE",
                            TextStyle(color = Color.White.copy(alpha = alpha), fontSize = 14.sp)
                        )
                        drawText(label, topLeft = Offset(-label.size.width / 2f, -label.size.height / 2f))
                    }
                }
            }
        }
    }
}
