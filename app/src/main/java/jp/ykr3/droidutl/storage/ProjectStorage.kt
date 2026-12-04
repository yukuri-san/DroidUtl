package jp.ykr3.droidutl.storage

import android.content.Context
import jp.ykr3.droidutl.core.Project
import jp.ykr3.droidutl.core.ProjectJson
import java.io.File

/** Saves/loads the current project as JSON in app-internal storage. */
class ProjectStorage(context: Context) {
    private val file = File(context.filesDir, "project.json")

    fun save(project: Project) {
        file.writeText(ProjectJson.toJson(project))
    }

    fun load(): Project? {
        if (!file.exists()) return null
        return runCatching { ProjectJson.fromJson(file.readText()) }.getOrNull()
    }
}
