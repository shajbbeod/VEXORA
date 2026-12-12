package com.vexora.editor

/**
 * Modelo independiente de Android para un proyecto de edición.
 * Los tiempos son milisegundos relativos al archivo de origen.
 */
data class EditorClip(
    val id: String,
    val source: String,
    val sourceStartMs: Long,
    val sourceEndMs: Long,
    val order: Int,
    val volume: Float = 1f
) {
    val durationMs: Long get() = sourceEndMs - sourceStartMs

    init {
        require(id.isNotBlank()) { "El clip necesita un identificador." }
        require(source.isNotBlank()) { "El clip necesita un archivo de origen." }
        require(sourceStartMs >= 0L && sourceEndMs > sourceStartMs) {
            "El rango del clip no es válido."
        }
        require(volume in 0f..2f) { "El volumen debe estar entre 0 y 200 %." }
    }
}

data class TextOverlay(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val x: Float = 0.5f,
    val y: Float = 0.5f
) {
    init {
        require(id.isNotBlank())
        require(text.isNotBlank())
        require(startMs >= 0L && endMs > startMs)
        require(x in 0f..1f && y in 0f..1f)
    }
}

data class AudioTrack(
    val source: String,
    val startMs: Long = 0L,
    val endMs: Long,
    val volume: Float = 1f
) {
    init {
        require(source.isNotBlank())
        require(startMs >= 0L && endMs > startMs)
        require(volume in 0f..2f)
    }
}

data class VideoAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val blackAndWhite: Boolean = false
) {
    init {
        require(brightness in -1f..1f)
        require(contrast in 0f..2f)
    }
}

data class EditorProject(
    val clips: List<EditorClip> = emptyList(),
    val overlays: List<TextOverlay> = emptyList(),
    val audio: AudioTrack? = null,
    val adjustments: VideoAdjustments = VideoAdjustments()
) {
    val durationMs: Long get() = clips.sortedBy { it.order }.sumOf { it.durationMs }

    init {
        require(clips.map { it.id }.distinct().size == clips.size) {
            "No puede haber identificadores de clip repetidos."
        }
        require(clips.map { it.order }.distinct().size == clips.size) {
            "El orden de los clips debe ser único."
        }
        require(overlays.map { it.id }.distinct().size == overlays.size) {
            "No puede haber identificadores de texto repetidos."
        }
    }

    fun addClip(clip: EditorClip): EditorProject {
        require(clips.none { it.id == clip.id }) { "El clip ya existe." }
        val normalized = clips.size
        return copy(clips = (clips + clip.copy(order = normalized)))
    }

    fun splitClip(id: String, positionInClipMs: Long, rightId: String): EditorProject {
        require(rightId.isNotBlank() && clips.none { it.id == rightId }) {
            "El identificador del nuevo clip no es válido."
        }
        val clip = clips.firstOrNull { it.id == id } ?: error("No se encontró el clip.")
        require(positionInClipMs > 0L && positionInClipMs < clip.durationMs) {
            "La división debe estar dentro del clip."
        }
        val left = clip.copy(sourceEndMs = clip.sourceStartMs + positionInClipMs)
        val right = clip.copy(
            id = rightId,
            sourceStartMs = clip.sourceStartMs + positionInClipMs
        )
        val updated = clips.map { if (it.id == id) left else it }
            .plus(right)
            .sortedBy { it.order }
            .mapIndexed { index, item -> item.copy(order = index) }
        return copy(clips = updated)
    }

    fun removeClip(id: String): EditorProject {
        require(clips.any { it.id == id }) { "No se encontró el clip." }
        return copy(clips = clips.filterNot { it.id == id }
            .sortedBy { it.order }
            .mapIndexed { index, clip -> clip.copy(order = index) })
    }

    fun moveClip(id: String, newIndex: Int): EditorProject {
        val ordered = clips.sortedBy { it.order }.toMutableList()
        val oldIndex = ordered.indexOfFirst { it.id == id }
        require(oldIndex >= 0) { "No se encontró el clip." }
        require(newIndex in ordered.indices) { "La nueva posición no es válida." }
        val item = ordered.removeAt(oldIndex)
        ordered.add(newIndex, item)
        return copy(clips = ordered.mapIndexed { index, clip -> clip.copy(order = index) })
    }

    fun withOverlay(overlay: TextOverlay): EditorProject {
        require(overlays.none { it.id == overlay.id }) { "El texto ya existe." }
        return copy(overlays = overlays + overlay)
    }

    fun withAudio(track: AudioTrack?): EditorProject = copy(audio = track)

    fun withAdjustments(value: VideoAdjustments): EditorProject = copy(adjustments = value)
}

/** Historial inmutable de proyectos para deshacer y rehacer operaciones completas. */
class EditorHistory(initial: EditorProject = EditorProject(), private val limit: Int = 50) {
    private val undo = ArrayList<EditorProject>()
    private val redo = ArrayList<EditorProject>()
    var current: EditorProject = initial
        private set

    init { require(limit > 0) }

    fun apply(change: (EditorProject) -> EditorProject) {
        val next = change(current)
        if (next == current) return
        undo.add(current)
        if (undo.size > limit) undo.removeAt(0)
        current = next
        redo.clear()
    }

    fun undo(): Boolean {
        if (undo.isEmpty()) return false
        redo.add(current)
        current = undo.removeAt(undo.lastIndex)
        return true
    }

    fun redo(): Boolean {
        if (redo.isEmpty()) return false
        undo.add(current)
        if (undo.size > limit) undo.removeAt(0)
        current = redo.removeAt(redo.lastIndex)
        return true
    }

    fun canUndo(): Boolean = undo.isNotEmpty()
    fun canRedo(): Boolean = redo.isNotEmpty()
}
