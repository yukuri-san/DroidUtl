package jp.ykr3.droidutl.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ykr3.droidutl.core.ItemType
import jp.ykr3.droidutl.core.Project

private val TrackHeight = 36.dp
private const val LabelWidthPx = 0f // labels drawn inside tracks

/**
 * Multi-layer timeline. Tap/drag scrubs the playhead; tapping an item
 * selects it. Works with touch and with mouse (ChromeOS) alike.
 */
@Composable
fun TimelineView(
    project: Project,
    timeMs: Long,
    selectedItemId: String?,
    onSeek: (Long) -> Unit,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val pxPerMs = 0.08f // 80 px per second

    fun timeAt(x: Float): Long = (x / pxPerMs).toLong().coerceIn(0, project.durationMs)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(TrackHeight * project.layers.size.coerceAtLeast(1))
            .pointerInput(project) {
                detectTapGestures { offset ->
                    onSeek(timeAt(offset.x))
                }
            }
            .pointerInput(project) {
                detectDragGestures(
                    onDragStart = { offset -> onSeek(timeAt(offset.x)) },
                    onDrag = { change, _ ->
                        change.consume()
                        onSeek(timeAt(change.position.x))
                    }
                )
            }
            .pointerInput(project, selectedItemId) {
                detectTapGestures { offset ->
                    // Selection: find the item under the tap.
                    val trackH = size.height / project.layers.size.coerceAtLeast(1)
                    val layerIdx = (offset.y / trackH).toInt()
                    val t = timeAt(offset.x)
                    val item = project.layers.getOrNull(layerIdx)?.items
                        ?.firstOrNull { t in it.startMs until it.endMs }
                    onSelect(item?.id)
                }
            }
    ) {
        val trackH = size.height / project.layers.size.coerceAtLeast(1)
        project.layers.forEachIndexed { idx, layer ->
            val top = idx * trackH
            drawRect(
                color = if (idx % 2 == 0) Color(0xFF1E1E24) else Color(0xFF232329),
                topLeft = Offset(0f, top),
                size = Size(size.width, trackH)
            )
            for (item in layer.items) {
                val x = item.startMs * pxPerMs
                val w = (item.durationMs * pxPerMs).coerceAtLeast(6f)
                val color = when (item.type) {
                    ItemType.TEXT -> Color(0xFF7E57C2)
                    ItemType.IMAGE -> Color(0xFF26A69A)
                    ItemType.COLOR -> Color(item.colorArgb)
                }
                drawRoundRect(
                    color = if (item.id == selectedItemId) Color(0xFFFFC107) else color,
                    topLeft = Offset(x + 1f, top + 4f),
                    size = Size(w - 2f, trackH - 8f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                val label = when (item.type) {
                    ItemType.TEXT -> item.text
                    ItemType.IMAGE -> "画像"
                    ItemType.COLOR -> "背景"
                }
                if (label.isNotEmpty() && w > 30f) {
                    val layout = textMeasurer.measure(
                        label,
                        TextStyle(color = Color.White, fontSize = 11.sp)
                    )
                    drawText(layout, topLeft = Offset(x + 6f, top + trackH / 2f - layout.size.height / 2f))
                }
            }
            // Layer name at the left edge.
            val nameLayout = textMeasurer.measure(
                layer.name,
                TextStyle(color = Color(0xFFAAAAAA), fontSize = 10.sp)
            )
            drawText(nameLayout, topLeft = Offset(4f + LabelWidthPx, top + 2f))
        }
        // Playhead
        val px = timeMs * pxPerMs
        drawLine(Color(0xFFFF5252), Offset(px, 0f), Offset(px, size.height), strokeWidth = 2.5f)
        drawCircle(Color(0xFFFF5252), radius = 6f, center = Offset(px, 6f))
    }
}
