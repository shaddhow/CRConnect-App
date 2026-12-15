package com.example.crconnect.student

import com.example.crconnect.student.notifications.RoutineNotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun findConflictingClass_detectsOverlapAndExcludesSelf() {
        val c1 = ClassModel(id = "c1", timeSlot = "09:45 AM - 11:15 AM", courseName = "CSE 341 (MJ)", room = "Room 2808")
        val c2 = ClassModel(id = "c2", timeSlot = "11:15 AM - 12:45 PM", courseName = "CSE 208 (AAG)", room = "Room 2517")
        val classes = listOf(c1, c2)

        assertNotNull(findConflictingClass(classes, "10:30 AM - 11:30 AM"))
        assertNull(findConflictingClass(classes, "09:45 AM - 11:15 AM", excludeClassId = "c1"))
        assertNull(findConflictingClass(classes, "01:15 PM - 02:45 PM"))
        assertNull(findConflictingClass(classes, "invalid"))
    }

    @Test
    fun formatShareText_includesTypeCancelledNoteAndMeetingLink() {
        val c1 = ClassModel(
            id = "c1",
            timeSlot = "11:15 AM - 12:45 PM",
            courseName = "CSE 208 (AAG)",
            room = "Room 2517",
            classType = "Online",
            meetingLink = "https://meet.google.com/abc-defg-hij",
            reminderNote = "Bring assignment",
            isCancelledToday = true
        )
        val dayText = formatDayRoutineShareText("Wednesday", listOf(c1))
        assertTrue(dayText.contains("Wednesday Routine (1 class):"))
        assertTrue(dayText.contains("[Online]"))
        assertTrue(dayText.contains("[CANCELLED]"))

        val singleText = formatSingleClassShareText("Wednesday", c1)
        assertTrue(singleText.contains("Join: https://meet.google.com/abc-defg-hij"))
        assertTrue(singleText.contains("Note: Bring assignment"))
        assertTrue(singleText.contains("[CANCELLED TODAY]"))
    }

    @Test
    fun resolveEffectiveReminderMinutes_handlesDefaultMuteAndCustom() {
        assertEquals(15, RoutineNotificationHelper.resolveEffectiveReminderMinutes(null, 15))
        assertEquals(0, RoutineNotificationHelper.resolveEffectiveReminderMinutes(0, 15))
        assertEquals(30, RoutineNotificationHelper.resolveEffectiveReminderMinutes(30, 15))
    }

    @Test
    fun legacyClassEntryJson_deserializesAndCopiesWithoutNullPointerException() {
        val legacyJson = """{"day":"WED","course":"CSE 208","faculty":"AAG","room":"2517","startTime":"11:15 AM","endTime":"12:45 PM"}"""
        val entry = com.google.gson.Gson().fromJson(legacyJson, ClassEntry::class.java)
        val copied = entry.copy(day = "WED")
        assertEquals("CSE 208", copied.course)
        assertNull(copied.reminderMinutes)
        assertNull(copied.reminderNote)
        assertNull(copied.classType)
        assertNull(copied.meetingLink)
    }
}
