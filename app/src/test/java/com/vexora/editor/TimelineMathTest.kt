package com.vexora.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TimelineMathTest {
    @Test
    fun trimAcceptsRangeInsideVideo() {
        assertEquals(ClipRange(1_000, 4_000), TimelineMath.trim(5_000, 1_000, 4_000))
    }

    @Test
    fun trimRejectsEndOutsideVideo() {
        assertThrows(IllegalArgumentException::class.java) {
            TimelineMath.trim(5_000, 1_000, 6_000)
        }
    }

    @Test
    fun splitReturnsTwoAdjacentClips() {
        val (left, right) = TimelineMath.split(ClipRange(0, 10_000), 4_000)
        assertEquals(ClipRange(0, 4_000), left)
        assertEquals(ClipRange(4_000, 10_000), right)
        assertEquals(10_000L, left.durationMs + right.durationMs)
    }

    @Test
    fun splitRejectsBoundary() {
        assertThrows(IllegalArgumentException::class.java) {
            TimelineMath.split(ClipRange(0, 10_000), 10_000)
        }
    }

    @Test
    fun removeMiddleReturnsBothRemainingParts() {
        assertEquals(
            listOf(ClipRange(0, 3_000), ClipRange(7_000, 10_000)),
            TimelineMath.remove(ClipRange(0, 10_000), 3_000, 7_000)
        )
    }

    @Test
    fun removeWholeClipReturnsEmptyList() {
        assertEquals(emptyList<ClipRange>(), TimelineMath.remove(ClipRange(0, 10_000), 0, 10_000))
    }
}
