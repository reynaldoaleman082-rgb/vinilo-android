package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlbumTest {
    private fun track(
        id: String,
        title: String,
        artist: String,
        album: String,
        artwork: String? = null
    ) = Track(id, title, artist, album, 1_000, artwork)

    @Test
    fun `agrupa por artista y album`() {
        val albums = groupAlbums(
            listOf(
                track("1", "B", "Rey", "Uno"),
                track("2", "A", "Rey", "Uno"),
                track("3", "C", "Otro", "Dos")
            )
        )

        assertEquals(listOf("Dos", "Uno"), albums.map { it.title })
        assertEquals(listOf("A", "B"), albums[1].tracks.map { it.title })
        assertEquals(2, albums[1].tracks.size)
    }

    @Test
    fun `usa la primera caratula disponible`() {
        val albums = groupAlbums(
            listOf(
                track("1", "A", "Rey", "Uno"),
                track("2", "B", "Rey", "Uno", artwork = "/tmp/arte.jpg")
            )
        )

        assertEquals("/tmp/arte.jpg", albums.single().artworkPath)
    }

    @Test
    fun `sin caratula devuelve null`() {
        val albums = groupAlbums(listOf(track("1", "A", "Rey", "Uno")))
        assertNull(albums.single().artworkPath)
    }

    @Test
    fun `etiquetas vacias usan nombres de reserva`() {
        val album = groupAlbums(listOf(track("1", "A", "", ""))).single()
        assertEquals("Álbum desconocido", album.title)
        assertEquals("Artista desconocido", album.artist)
    }
}
