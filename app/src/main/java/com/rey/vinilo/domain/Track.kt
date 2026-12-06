package com.rey.vinilo.domain

/**
 * Una canción de la carpeta elegida por el usuario.
 *
 * `id` es la URI del documento; se usa como clave estable entre escaneos.
 */
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkPath: String?
) {
    val displayArtist: String
        get() = artist.ifBlank { "Artista desconocido" }

    val displayAlbum: String
        get() = album.ifBlank { "Álbum desconocido" }

    val formattedDuration: String
        get() = if (durationMs <= 0) "--:--" else formatTime(durationMs)
}
