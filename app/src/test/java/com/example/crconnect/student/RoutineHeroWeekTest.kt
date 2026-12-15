package com.example.crconnect.student

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineHeroWeekTest {

    @Test
    fun computeHeroRingDisplay_handlesEmptyDayLiveAndCountdowns() {
        val offDay = computeHeroRingDisplay("", "Nothing scheduled", false, null, hasClass = false)
        assertEquals("—", offDay.topText)
        assertEquals("", offDay.subText)
        assertEquals(0f, offDay.progress, 0.001f)

        val live = computeHeroRingDisplay("Ends in 30m", "HAPPENING NOW", true, 0.6f, hasClass = true)
        assertEquals("60%", live.topText)
        assertEquals("live", live.subText)
        assertEquals(0.6f, live.progress, 0.001f)

        val hoursAndMins = computeHeroRingDisplay("Starts in 10h 23m", "UP NEXT TODAY", false, null, hasClass = true)
        assertEquals("10h", hoursAndMins.topText)
        assertEquals("23m", hoursAndMins.subText)
        assertTrue(hoursAndMins.progress in 0.14f..0.92f)

        val minsOnly = computeHeroRingDisplay("Starts in 45m", "UP NEXT TODAY", false, null, hasClass = true)
        assertEquals("45m", minsOnly.topText)
        assertEquals("left", minsOnly.subText)
        assertTrue(minsOnly.progress in 0.35f..0.96f)

        val done = computeHeroRingDisplay("Done", "SCHEDULED FOR TUESDAY", false, null, hasClass = true)
        assertEquals("Done", done.topText)
        assertEquals(1f, done.progress, 0.001f)
    }

    @Test
    fun formatWeekDayLegend_formatsPluralSingularAndOffDays() {
        assertEquals("2 classes on Wed 16 Dec", formatWeekDayLegend("WED", 16, "Dec", 2))
        assertEquals("1 class on Tue 15 Dec", formatWeekDayLegend("TUE", 15, "Dec", 1))
        assertEquals("No classes on Fri 18 Dec", formatWeekDayLegend("FRI", 18, "Dec", 0))
        assertEquals("No classes on Sat 12", formatWeekDayLegend("SAT", 12, "", 0))
    }

    @Test
    fun heroGradientForVariant_returnsDistinctPaletteForEachAccentColor() {
        val palettes = CardColorVariant.values().map { heroGradientForVariant(it) }.toSet()
        assertEquals(CardColorVariant.values().size, palettes.size)
    }
}
