package com.rey.vinilo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatModeTest {
    @Test
    fun `cicla desactivado todo una y vuelve a desactivado`() {
        assertEquals(RepeatMode.ALL, RepeatMode.OFF.next())
        assertEquals(RepeatMode.ONE, RepeatMode.ALL.next())
        assertEquals(RepeatMode.OFF, RepeatMode.ONE.next())
    }

    @Test
    fun `solo desactivado esta apagado`() {
        assertFalse(RepeatMode.OFF.isEnabled)
        assertTrue(RepeatMode.ALL.isEnabled)
        assertTrue(RepeatMode.ONE.isEnabled)
    }
}
