package com.rey.vinilo.domain

/** Filtra por título, artista o álbum, sin distinguir mayúsculas. */
fun filterTracks(tracks: List<Track>, query: String): List<Track> {
    val text = query.trim()
    if (text.isEmpty()) return tracks
    return tracks.filter { track ->
        track.title.contains(text, ignoreCase = true) ||
            track.displayArtist.contains(text, ignoreCase = true) ||
            track.displayAlbum.contains(text, ignoreCase = true)
    }
}
