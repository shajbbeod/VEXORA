package com.vexora.editor

import android.content.Context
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
    val splitPointsMs: List<Int> = emptyList(),
    val previewSpeed: Float = 1f,
    val sourceVolume: Int = 100,
    val muted: Boolean = false,
    val rotation: Float = 0f,
    val mirrored: Boolean = false,
    val brightness: Int = 0,
    val filterColor: Int = 0,
    val caption: String = "",
    val animationScale: Float = 1f,
    val animationOpacity: Float = 1f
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
                    } ?: emptyList(),
                    previewSpeed = item.optDouble("previewSpeed", 1.0).toFloat().coerceIn(0.25f, 2f),
                    sourceVolume = item.optInt("sourceVolume", 100).coerceIn(0, 100),
                    muted = item.optBoolean("muted", false),
                    rotation = item.optDouble("rotation", 0.0).toFloat(),
                    mirrored = item.optBoolean("mirrored", false),
                    brightness = item.optInt("brightness", 0).coerceIn(-50, 50),
                    filterColor = item.optInt("filterColor", 0),
                    caption = item.optString("caption", ""),
                    animationScale = item.optDouble("animationScale", 1.0).toFloat().coerceIn(0.5f, 2.5f),
                    animationOpacity = item.optDouble("animationOpacity", 1.0).toFloat().coerceIn(0f, 1f)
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
        projects.sortedByDescending { it.updatedAt }.take(50).forEach { array.put(it.toJson()) }
        writeSafely(array)
    }

    @Synchronized
    fun delete(id: String) {
        val array = JSONArray()
        all().filterNot { it.id == id }.forEach { array.put(it.toJson()) }
        writeSafely(array)
    }

    private fun VexoraProject.toJson() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("sourceUri", sourceUri)
        put("durationMs", durationMs)
        put("trimStartMs", trimStartMs)
        put("trimEndMs", trimEndMs)
        put("aspect", aspect)
        put("updatedAt", updatedAt)
        put("musicUri", musicUri ?: "")
        put("musicVolume", musicVolume)
        put("splitPointsMs", JSONArray().apply { splitPointsMs.forEach { put(it) } })
        put("previewSpeed", previewSpeed)
        put("sourceVolume", sourceVolume)
        put("muted", muted)
        put("rotation", rotation)
        put("mirrored", mirrored)
        put("brightness", brightness)
        put("filterColor", filterColor)
        put("caption", caption)
        put("animationScale", animationScale)
        put("animationOpacity", animationOpacity)
    }

    private fun writeSafely(array: JSONArray) {
        val temp = File(file.parentFile, file.name + ".tmp")
        val backup = File(file.parentFile, file.name + ".bak")
        temp.writeText(array.toString())
        if (file.exists()) {
            if (backup.exists()) backup.delete()
            if (!file.renameTo(backup)) {
                temp.delete()
                throw IllegalStateException("No se pudo proteger el guardado anterior.")
            }
        }
        if (!temp.renameTo(file)) {
            if (backup.exists()) backup.renameTo(file)
            temp.delete()
            throw IllegalStateException("No se pudo guardar el proyecto.")
        }
        if (backup.exists()) backup.delete()
    }
}
