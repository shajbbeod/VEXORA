package com.vexora.editor

import org.junit.Assert.*
import org.junit.Test

class EditorProjectTest {
    private fun clip(id: String, order: Int, start: Long = 0, end: Long = 10_000) =
        EditorClip(id, "content://videos/$id", start, end, order)

    @Test fun addSplitAndRemoveClipsPreserveDuration() {
        val project = EditorProject().addClip(clip("a", 0))
        val split = project.splitClip("a", 4_000, "b")
        assertEquals(10_000L, split.durationMs)
        assertEquals(2, split.clips.size)
        assertEquals(ClipRange(0, 4_000), ClipRange(
            split.clips.first { it.id == "a" }.sourceStartMs,
            split.clips.first { it.id == "a" }.sourceEndMs
        ))
        val removed = split.removeClip("b")
        assertEquals(4_000L, removed.durationMs)
        assertEquals(listOf(0), removed.clips.map { it.order })
    }

    @Test fun movingClipChangesOrderButNotDuration() {
        val project = EditorProject()
            .addClip(clip("a", 0))
            .addClip(clip("b", 1, 0, 5_000))
            .addClip(clip("c", 2, 0, 2_000))
        val moved = project.moveClip("c", 0)
        assertEquals(listOf("c", "a", "b"), moved.clips.sortedBy { it.order }.map { it.id })
        assertEquals(project.durationMs, moved.durationMs)
    }

    @Test fun splitRejectsInvalidPosition() {
        val project = EditorProject().addClip(clip("a", 0))
        assertThrows(IllegalArgumentException::class.java) {
            project.splitClip("a", 10_000, "b")
        }
    }

    @Test fun historyUndoRedoAndNewChangeClearsRedo() {
        val history = EditorHistory()
        history.apply { it.addClip(clip("a", 0)) }
        assertTrue(history.canUndo())
        assertTrue(history.undo())
        assertTrue(history.current.clips.isEmpty())
        assertTrue(history.canRedo())
        assertTrue(history.redo())
        assertEquals(1, history.current.clips.size)
        history.undo()
        history.apply { it.addClip(clip("b", 0)) }
        assertFalse(history.canRedo())
    }

    @Test fun historyRespectsConfiguredLimit() {
        val history = EditorHistory(limit = 2)
        history.apply { it.addClip(clip("a", 0)) }
        history.apply { it.addClip(clip("b", 1)) }
        history.apply { it.addClip(clip("c", 2)) }
        assertTrue(history.undo())
        assertTrue(history.undo())
        assertFalse(history.undo())
    }

    @Test fun rejectsInvalidVolumeAndDuplicateIds() {
        assertThrows(IllegalArgumentException::class.java) {
            EditorClip("a", "source", 0, 100, 0, 3f)
        }
        val project = EditorProject().addClip(clip("a", 0))
        assertThrows(IllegalArgumentException::class.java) {
            project.addClip(clip("a", 1))
        }
    }

    @Test fun textAndFiltersAreValidatedAndStored() {
        val project = EditorProject()
            .withOverlay(TextOverlay("t", "Hola", 0, 2_000))
            .withAdjustments(VideoAdjustments(brightness = 0.2f, contrast = 1.2f, blackAndWhite = true))
            .withAudio(AudioTrack("content://audio/1", endMs = 5_000, volume = 0.8f))
        assertEquals("Hola", project.overlays.single().text)
        assertEquals(0.8f, project.audio!!.volume)
        assertTrue(project.adjustments.blackAndWhite)
    }
}
