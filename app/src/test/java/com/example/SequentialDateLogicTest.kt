package com.example

import com.example.ui.components.SequentialDateLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SequentialDateLogicTest {
    @Test
    fun leapYearCalculation_handlesCenturiesAndFourYearRules() {
        assertTrue(SequentialDateLogic.isLeapYear(2024))
        assertTrue(SequentialDateLogic.isLeapYear(2028))
        assertTrue(SequentialDateLogic.isLeapYear(2000))
        assertFalse(SequentialDateLogic.isLeapYear(2025))
        assertFalse(SequentialDateLogic.isLeapYear(2026))
        assertFalse(SequentialDateLogic.isLeapYear(1900))
    }

    @Test
    fun daysInMonth_returnsCorrectDayCountsIncludingLeapFebruary() {
        assertEquals(29, SequentialDateLogic.daysInMonth(2024, 2))
        assertEquals(28, SequentialDateLogic.daysInMonth(2025, 2))
        assertEquals(31, SequentialDateLogic.daysInMonth(2026, 1))
        assertEquals(30, SequentialDateLogic.daysInMonth(2026, 4))
        assertEquals(31, SequentialDateLogic.daysInMonth(2026, 12))
    }

    @Test
    fun formatIsoDate_formatsStrictlyAsYyyyMmDd() {
        assertEquals("2024-02-29", SequentialDateLogic.formatIsoDate(2024, 2, 29))
        assertEquals("2026-05-07", SequentialDateLogic.formatIsoDate(2026, 5, 7))
    }
}
