package jp.ykr3.droidutl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import jp.ykr3.droidutl.core.ItemType
import jp.ykr3.droidutl.core.NativeBridge
import jp.ykr3.droidutl.core.Project
import jp.ykr3.droidutl.core.TimelineItem
import jp.ykr3.droidutl.core.TransformState
import jp.ykr3.droidutl.storage.ProjectStorage

@Composable
fun EditorScreen() {
    val context = LocalContext.current
    val storage = remember { ProjectStorage(context) }

    var project by remember { mutableStateOf(storage.load() ?: Project.sample()) }
    var timeMs by remember { mutableLongStateOf(0L) }
    var playing by remember { mutableStateOf(false) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var lastFrame = 0L
        while (true) {
            withFrameMillis { frame ->
                if (lastFrame != 0L) {
                    val delta = frame - lastFrame
                    timeMs = if (timeMs + delta >= project.durationMs) {
                        playing = false
                        project.durationMs
                    } else {
                        timeMs + delta
                    }
                }
                lastFrame = frame
            }
        }
    }

    val selected = selectedItemId?.let { project.findItem(it) }
    val selectedTransform = selected?.transformAt(timeMs)

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("DroidUtl 0.1.0", style = MaterialTheme.typography.titleLarge)
            Text(
                "ネイティブコア: " + if (NativeBridge.available) {
                    runCatching { NativeBridge.nativeCoreVersion() }.getOrDefault("loaded")
                } else {
                    "未使用（Kotlinフォールバックで動作中）"
                },
                style = MaterialTheme.typography.bodySmall
            )

            PreviewView(project = project, timeMs = timeMs)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (timeMs >= project.durationMs) timeMs = 0
                    playing = !playing
                }) { Text(if (playing) "⏸ 一時停止" else "▶ 再生") }
                OutlinedButton(onClick = { playing = false; timeMs = 0 }) { Text("⏮ 先頭") }
                Text(
                    String.format("%.2f / %.2f 秒", timeMs / 1000.0, project.durationMs / 1000.0),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            TimelineView(
                project = project,
                timeMs = timeMs,
                selectedItemId = selectedItemId,
                onSeek = { playing = false; timeMs = it },
                onSelect = { selectedItemId = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = {
                    val layer = project.layers.firstOrNull() ?: return@OutlinedButton
                    val item = TimelineItem(
                        id = Project.newId(),
                        type = ItemType.TEXT,
                        startMs = timeMs,
                        durationMs = 3000,
                        text = "テキスト",
                        baseTransform = TransformState(scaleX = 2f, scaleY = 2f)
                    )
                    project = project.addItem(layer.id, item)
                    selectedItemId = item.id
                }) { Text("＋ テキスト追加") }
                OutlinedButton(onClick = {
                    val layer = project.layers.lastOrNull() ?: return@OutlinedButton
                    val item = TimelineItem(
                        id = Project.newId(),
                        type = ItemType.COLOR,
                        startMs = 0,
                        durationMs = project.durationMs,
                        colorArgb = 0xFF263238.toInt()
                    )
                    project = project.addItem(layer.id, item)
                    selectedItemId = item.id
                }) { Text("＋ 背景追加") }
                Button(onClick = {
                    storage.save(project)
                    status = "保存しました"
                }) { Text("💾 保存") }
            }
            if (status.isNotEmpty()) Text(status, style = MaterialTheme.typography.bodySmall)

            Spacer(Modifier.height(4.dp))
            Text("プロパティ", style = MaterialTheme.typography.titleMedium)
            if (selected == null || selectedTransform == null) {
                Text("タイムラインのアイテムをタップすると、現在時刻での値が表示されます。")
            } else {
                val layer = project.layerOf(selected.id)
                Text("種類: ${selected.type} / レイヤー: ${layer?.name ?: "-"}")
                Text("開始: ${selected.startMs} ms / 長さ: ${selected.durationMs} ms / キーフレーム: ${selected.keyframes.size} 個")
                if (selected.type == ItemType.TEXT) Text("テキスト: ${selected.text}")
                Text(
                    String.format(
                        "現在時刻での変換 — X: %.0f  Y: %.0f  Z: %.0f  拡大率: %.2f / %.2f  回転: %.0f°  不透明度: %.0f%%",
                        selectedTransform.x, selectedTransform.y, selectedTransform.z,
                        selectedTransform.scaleX, selectedTransform.scaleY,
                        selectedTransform.rotationDeg, selectedTransform.opacity * 100
                    )
                )
            }
        }
    }
}
