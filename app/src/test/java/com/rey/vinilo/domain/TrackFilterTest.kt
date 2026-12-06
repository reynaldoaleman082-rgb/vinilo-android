package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackFilterTest {
    private val tracks = listOf(
        Track("1", "Noche", "Rey", "Álbum A", 1_000, null),
        Track("2", "Día", "Otro", "Álbum B", 1_000, null)
    )

    @Test
    fun `sin consulta devuelve todo`() {
        assertEquals(tracks, filterTracks(tracks, ""))
        assertEquals(tracks, filterTracks(tracks, "   "))
    }

    @Test
    fun `busca por titulo artista y album`() {
        assertEquals(listOf(tracks[0]), filterTracks(tracks, "noche"))
        assertEquals(listOf(tracks[0]), filterTracks(tracks, "rey"))
        assertEquals(listOf(tracks[1]), filterTracks(tracks, "álbum b"))
    }

    @Test
    fun `ignora mayusculas y espacios`() {
        assertEquals(listOf(tracks[1]), filterTracks(tracks, "  DÍA  "))
    }

    @Test
    fun `devuelve vacio si no coincide`() {
        assertEquals(emptyList<Track>(), filterTracks(tracks, "inexistente"))
    }
}
