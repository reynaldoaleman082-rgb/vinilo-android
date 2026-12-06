package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackTest {
    private fun track(durationMs: Long) = Track(
        id = "content://documento",
        title = "Canción",
        artist = "",
        album = "",
        durationMs = durationMs,
        artworkPath = null
    )

    @Test
    fun `formatea minutos y segundos`() {
        assertEquals("3:05", track(185_000).formattedDuration)
    }

    @Test
    fun `formatea horas cuando dura mas de una hora`() {
        assertEquals("1:01:01", track(3_661_000).formattedDuration)
    }

    @Test
    fun `duracion desconocida usa guiones`() {
        assertEquals("--:--", track(0).formattedDuration)
    }

    @Test
    fun `usa nombres de reserva cuando faltan etiquetas`() {
        val cancion = track(1_000)
        assertEquals("Artista desconocido", cancion.displayArtist)
        assertEquals("Álbum desconocido", cancion.displayAlbum)
    }
}
