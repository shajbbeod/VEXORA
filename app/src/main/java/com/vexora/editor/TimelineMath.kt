package com.vexora.editor

/**
 * Rango temporal de un clip, expresado en milisegundos.
 * Esta clase no depende de Android para que sus reglas se puedan probar en JVM.
 */
data class ClipRange(val startMs: Long, val endMs: Long) {
    val durationMs: Long get() = endMs - startMs

    init {
        require(startMs >= 0L) { "El inicio no puede ser negativo." }
        require(endMs > startMs) { "El final debe ser posterior al inicio." }
    }
}

object TimelineMath {
    /** Construye un rango válido dentro de la duración del medio. */
    fun trim(durationMs: Long, startMs: Long, endMs: Long): ClipRange {
        require(durationMs > 0L) { "La duración del video debe ser mayor que cero." }
        require(startMs >= 0L && endMs <= durationMs && endMs > startMs) {
            "El rango de recorte está fuera de los límites del video."
        }
        return ClipRange(startMs, endMs)
    }

    /** Divide un clip en la posición indicada y devuelve las dos partes en orden. */
    fun split(range: ClipRange, positionMs: Long): Pair<ClipRange, ClipRange> {
        require(positionMs > range.startMs && positionMs < range.endMs) {
            "El punto de división debe estar dentro del clip."
        }
        return ClipRange(range.startMs, positionMs) to ClipRange(positionMs, range.endMs)
    }

    /** Elimina una sección del clip y devuelve los fragmentos que permanecen. */
    fun remove(range: ClipRange, removeStartMs: Long, removeEndMs: Long): List<ClipRange> {
        require(removeStartMs >= range.startMs && removeEndMs <= range.endMs &&
            removeEndMs > removeStartMs) {
            "La sección que se desea eliminar no es válida."
        }
        val remaining = ArrayList<ClipRange>(2)
        if (removeStartMs > range.startMs) {
            remaining += ClipRange(range.startMs, removeStartMs)
        }
        if (removeEndMs < range.endMs) {
            remaining += ClipRange(removeEndMs, range.endMs)
        }
        return remaining
    }
}
