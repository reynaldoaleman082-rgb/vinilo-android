package com.rey.vinilo.domain

/** Modo de repetición de la cola. */
enum class RepeatMode {
    OFF,
    ALL,
    ONE;

    val isEnabled: Boolean get() = this != OFF

    /** Desactivado → toda la lista → una canción → desactivado. */
    fun next(): RepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}
