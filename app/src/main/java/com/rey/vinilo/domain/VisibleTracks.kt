package com.rey.vinilo.domain

/** Devuelve las canciones que el usuario no ha quitado de la lista. */
fun visibleTracks(tracks: List<Track>, hiddenIds: Set<String>): List<Track> =
    if (hiddenIds.isEmpty()) tracks else tracks.filterNot { it.id in hiddenIds }
