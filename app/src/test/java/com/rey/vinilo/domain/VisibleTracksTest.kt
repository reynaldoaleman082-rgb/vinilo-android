package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VisibleTracksTest {
    private val tracks = listOf(
        Track("1", "Uno", "", "", 1_000, null),
        Track("2", "Dos", "", "", 1_000, null),
        Track("3", "Tres", "", "", 1_000, null)
    )

    @Test
    fun `sin ocultas devuelve la misma lista`() {
        assertEquals(tracks, visibleTracks(tracks, emptySet()))
    }

    @Test
    fun `quita solo las ocultas`() {
        assertEquals(
            listOf(tracks[0], tracks[2]),
            visibleTracks(tracks, setOf("2"))
        )
    }

    @Test
    fun `si todo esta oculto devuelve vacio`() {
        assertEquals(
            emptyList<Track>(),
            visibleTracks(tracks, setOf("1", "2", "3"))
        )
    }
}
