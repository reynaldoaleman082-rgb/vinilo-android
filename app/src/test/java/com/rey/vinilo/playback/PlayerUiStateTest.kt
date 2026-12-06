package com.rey.vinilo.playback

import com.rey.vinilo.domain.Track
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerUiStateTest {
    private val track = Track("id", "Título", "Artista", "Álbum", 120_000, null)

    @Test
    fun `progreso entre cero y uno`() {
        assertEquals(
            0.5f,
            PlayerUiState(track = track, positionMs = 60_000, durationMs = 120_000).progress
        )
        assertEquals(
            1f,
            PlayerUiState(track = track, positionMs = 200_000, durationMs = 120_000).progress
        )
        assertEquals(0f, PlayerUiState().progress)
    }
}
