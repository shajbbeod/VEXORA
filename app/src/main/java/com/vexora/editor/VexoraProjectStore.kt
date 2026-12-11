package com.vexora.editor

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class VexoraProject(
    val id: String,
    val name: String,
    val sourceUri: String,
    val durationMs: Int,
    val trimStartMs: Int,
    val trimEndMs: Int,
    val aspect: String,
    val updatedAt: Long,
    val musicUri: String? = null,
    val musicVolume: Int = 80,
    val splitPointsMs: List<Int> = emptyList()
)

class VexoraProjectStore(context: Context) {
    private val file = File(context.filesDir, "vexora_projects.json")

    @Synchronized
    fun all(): List<VexoraProject> {
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText())
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                VexoraProject(
                    id = item.optString("id"),
                    name = item.optString("name", "Proyecto"),
                    sourceUri = item.optString("sourceUri"),
                    durationMs = item.optInt("durationMs"),
                    trimStartMs = item.optInt("trimStartMs"),
                    trimEndMs = item.optInt("trimEndMs"),
                    aspect = item.optString("aspect", "Original"),
                    updatedAt = item.optLong("updatedAt"),
                    musicUri = item.optString("musicUri").takeIf { it.isNotBlank() },
                    musicVolume = item.optInt("musicVolume", 80).coerceIn(0, 100),
                    splitPointsMs = item.optJSONArray("splitPointsMs")?.let { points ->
                        (0 until points.length()).map { points.optInt(it) }.filter { it > 0 }
                    } ?: emptyList()
                ).takeIf { it.id.isNotBlank() && it.sourceUri.isNotBlank() }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun save(project: VexoraProject) {
        val projects = all().filterNot { it.id == project.id }.toMutableList()
        projects.add(project)
        val array = JSONArray()
        projects.sortedByDescending { it.updatedAt }.take(50).forEach { p ->
            array.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("sourceUri", p.sourceUri)
                put("durationMs", p.durationMs)
                put("trimStartMs", p.trimStartMs)
                put("trimEndMs", p.trimEndMs)
                put("aspect", p.aspect)
                put("updatedAt", p.updatedAt)
                put("musicUri", p.musicUri ?: "")
                put("musicVolume", p.musicVolume)
                put("splitPointsMs", JSONArray().apply { p.splitPointsMs.forEach { put(it) } })
            })
        }
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeText(array.toString())
        if (file.exists() && !file.delete()) throw IllegalStateException("No se pudo actualizar el índice de proyectos.")
        if (!temp.renameTo(file)) throw IllegalStateException("No se pudo guardar el proyecto.")
    }

    @Synchronized
    fun delete(id: String) {
        val array = JSONArray()
        all().filterNot { it.id == id }.forEach { p ->
            array.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("sourceUri", p.sourceUri)
                put("durationMs", p.durationMs); put("trimStartMs", p.trimStartMs)
                put("trimEndMs", p.trimEndMs); put("aspect", p.aspect); put("updatedAt", p.updatedAt)
                put("musicUri", p.musicUri ?: "")
                put("musicVolume", p.musicVolume)
                put("splitPointsMs", JSONArray().apply { p.splitPointsMs.forEach { put(it) } })
            })
        }
        file.writeText(array.toString())
    }
}
