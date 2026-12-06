package com.rey.vinilo.domain

/** Un álbum de la biblioteca, con sus canciones en orden alfabético. */
data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val tracks: List<Track>,
    val artworkPath: String?
)

/**
 * Agrupa las canciones por artista y álbum.
 *
 * Se usa la etiqueta sin sustituir para la clave, así «» y «Álbum desconocido»
 * no se mezclan con un álbum real del mismo nombre. El orden es alfabético.
 */
fun groupAlbums(tracks: List<Track>): List<Album> {
    val groups = LinkedHashMap<String, MutableList<Track>>()
    for (track in tracks) {
        val key = track.artist + "\u0000" + track.album
        groups.getOrPut(key) { mutableListOf() }.add(track)
    }

    return groups.map { (key, members) ->
        val first = members.first()
        Album(
            id = key,
            title = first.displayAlbum,
            artist = first.displayArtist,
            tracks = members.sortedBy { it.title.lowercase() },
            artworkPath = members.firstNotNullOfOrNull { it.artworkPath }
        )
    }.sortedBy { it.title.lowercase() }
}
