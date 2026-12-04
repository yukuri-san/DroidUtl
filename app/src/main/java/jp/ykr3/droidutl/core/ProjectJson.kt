package jp.ykr3.droidutl.core

import org.json.JSONArray
import org.json.JSONObject

/** Project <-> JSON, using Android's built-in org.json (no extra dependency). */
object ProjectJson {

    fun toJson(project: Project): String {
        val root = JSONObject()
        root.put("format", "droidutl-project")
        root.put("formatVersion", 1)
        root.put("name", project.name)
        root.put("width", project.width)
        root.put("height", project.height)
        root.put("fps", project.fps)
        root.put("durationMs", project.durationMs)
        val layers = JSONArray()
        for (layer in project.layers) {
            val l = JSONObject()
            l.put("id", layer.id)
            l.put("name", layer.name)
            l.put("visible", layer.visible)
            l.put("locked", layer.locked)
            val items = JSONArray()
            for (item in layer.items) items.put(itemToJson(item))
            l.put("items", items)
            layers.put(l)
        }
        root.put("layers", layers)
        return root.toString(2)
    }

    fun fromJson(text: String): Project {
        val root = JSONObject(text)
        val layers = mutableListOf<Layer>()
        val layerArr = root.optJSONArray("layers") ?: JSONArray()
        for (i in 0 until layerArr.length()) {
            val l = layerArr.getJSONObject(i)
            val items = mutableListOf<TimelineItem>()
            val itemArr = l.optJSONArray("items") ?: JSONArray()
            for (j in 0 until itemArr.length()) items += itemFromJson(itemArr.getJSONObject(j))
            layers += Layer(
                id = l.optString("id", Project.newId()),
                name = l.optString("name", "Layer ${i + 1}"),
                visible = l.optBoolean("visible", true),
                locked = l.optBoolean("locked", false),
                items = items
            )
        }
        return Project(
            name = root.optString("name", "Untitled"),
            width = root.optInt("width", 1280),
            height = root.optInt("height", 720),
            fps = root.optInt("fps", 30),
            durationMs = root.optLong("durationMs", 10_000),
            layers = layers
        )
    }

    private fun transformToJson(t: TransformState): JSONObject {
        val o = JSONObject()
        o.put("x", t.x.toDouble()); o.put("y", t.y.toDouble()); o.put("z", t.z.toDouble())
        o.put("scaleX", t.scaleX.toDouble()); o.put("scaleY", t.scaleY.toDouble())
        o.put("rotationDeg", t.rotationDeg.toDouble()); o.put("opacity", t.opacity.toDouble())
        return o
    }

    private fun transformFromJson(o: JSONObject?): TransformState {
        if (o == null) return TransformState.IDENTITY
        return TransformState(
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            z = o.optDouble("z", 0.0).toFloat(),
            scaleX = o.optDouble("scaleX", 1.0).toFloat(),
            scaleY = o.optDouble("scaleY", 1.0).toFloat(),
            rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
            opacity = o.optDouble("opacity", 1.0).toFloat()
        )
    }

    private fun itemToJson(item: TimelineItem): JSONObject {
        val o = JSONObject()
        o.put("id", item.id)
        o.put("type", item.type.name)
        o.put("startMs", item.startMs)
        o.put("durationMs", item.durationMs)
        o.put("text", item.text)
        o.put("colorArgb", item.colorArgb)
        if (item.imagePath != null) o.put("imagePath", item.imagePath)
        o.put("baseTransform", transformToJson(item.baseTransform))
        val kfs = JSONArray()
        for (kf in item.keyframes) {
            val k = JSONObject()
            k.put("timeMs", kf.timeMs)
            k.put("easingToNext", kf.easingToNext.name)
            k.put("transform", transformToJson(kf.transform))
            kfs.put(k)
        }
        o.put("keyframes", kfs)
        return o
    }

    private fun itemFromJson(o: JSONObject): TimelineItem {
        val kfs = mutableListOf<Keyframe>()
        val kfArr = o.optJSONArray("keyframes") ?: JSONArray()
        for (i in 0 until kfArr.length()) {
            val k = kfArr.getJSONObject(i)
            kfs += Keyframe(
                timeMs = k.optLong("timeMs", 0),
                transform = transformFromJson(k.optJSONObject("transform")),
                easingToNext = EasingType.fromName(k.optString("easingToNext"))
            )
        }
        return TimelineItem(
            id = o.optString("id", Project.newId()),
            type = runCatching { ItemType.valueOf(o.optString("type", "TEXT")) }.getOrDefault(ItemType.TEXT),
            startMs = o.optLong("startMs", 0),
            durationMs = o.optLong("durationMs", 1000),
            text = o.optString("text", ""),
            colorArgb = o.optInt("colorArgb", 0xFF3F51B5.toInt()),
            imagePath = if (o.has("imagePath")) o.optString("imagePath") else null,
            baseTransform = transformFromJson(o.optJSONObject("baseTransform")),
            keyframes = kfs
        )
    }
}
