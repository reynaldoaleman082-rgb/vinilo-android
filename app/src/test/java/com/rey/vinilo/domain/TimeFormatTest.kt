package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {
    @Test
    fun `segundos y minutos`() {
        assertEquals("0:00", formatTime(0))
        assertEquals("0:05", formatTime(5_000))
        assertEquals("1:05", formatTime(65_000))
        assertEquals("59:59", formatTime(3_599_000))
    }

    @Test
    fun `incluye horas cuando hace falta`() {
        assertEquals("1:00:00", formatTime(3_600_000))
        assertEquals("2:03:04", formatTime(7_384_000))
    }

    @Test
    fun `no muestra tiempos negativos`() {
        assertEquals("0:00", formatTime(-5_000))
    }
}
