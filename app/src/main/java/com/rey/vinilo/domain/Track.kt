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

    /** Duración en `m:ss`, o `h:mm:ss` si pasa de una hora. */
    val formattedDuration: String
        get() {
            val totalSeconds = durationMs / 1000
            if (totalSeconds <= 0) return "--:--"
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                "$hours:${minutes.twoDigits()}:${seconds.twoDigits()}"
            } else {
                "$minutes:${seconds.twoDigits()}"
            }
        }

    private fun Long.twoDigits(): String = toString().padStart(2, '0')
}
