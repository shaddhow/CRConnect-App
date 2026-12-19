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

        val done = computeHeroRingDisplay("Done", "TODAY'S SCHEDULE", false, null, hasClass = true)
        assertEquals("Done", done.topText)
        assertEquals(1f, done.progress, 0.001f)

        val scheduledFuture = computeHeroRingDisplay("2 classes", "SCHEDULED FOR SUNDAY", false, null, hasClass = true)
        assertEquals("Soon", scheduledFuture.topText)
        assertTrue(scheduledFuture.progress < 0.5f)

        val daysAndHours = computeHeroRingDisplay("Starts in 1d 22h", "SCHEDULED FOR SUNDAY", false, null, hasClass = true)
        assertEquals("1d", daysAndHours.topText)
        assertEquals("22h", daysAndHours.subText)
        assertTrue(daysAndHours.progress in 0.15f..0.85f)

        val pastDay = computeHeroRingDisplay("Ended", "PAST · MONDAY", false, null, hasClass = true)
        assertEquals("Ended", pastDay.topText)
        assertEquals(1f, pastDay.progress, 0.001f)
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

    @Test
    fun computeDayStripPillOffsetDp_calculatesExactSlotOffsetsAndHandlesInvalidInputs() {
        // 7 slots with 4dp gaps inside 304dp total width -> 6 * 4 = 24dp gaps, 280 / 7 = 40dp per slot, stride = 44dp
        assertEquals(0f, computeDayStripPillOffsetDp(304f, 4f, 7, 0), 0.001f)
        assertEquals(44f, computeDayStripPillOffsetDp(304f, 4f, 7, 1), 0.001f)
        assertEquals(264f, computeDayStripPillOffsetDp(304f, 4f, 7, 6), 0.001f)

        // Boundary clamping on out-of-range slot indices
        assertEquals(0f, computeDayStripPillOffsetDp(304f, 4f, 7, -3), 0.001f)
        assertEquals(264f, computeDayStripPillOffsetDp(304f, 4f, 7, 12), 0.001f)

        // Invalid / zero / negative dimensions
        assertEquals(0f, computeDayStripPillOffsetDp(0f, 4f, 7, 2), 0.001f)
        assertEquals(0f, computeDayStripPillOffsetDp(-50f, 4f, 7, 2), 0.001f)
        assertEquals(0f, computeDayStripPillOffsetDp(304f, 4f, 0, 0), 0.001f)
        assertEquals(100f, computeDayStripPillOffsetDp(350f, -5f, 7, 2), 0.001f)
    }

    @Test
    fun resolveDaySwitchDirection_usesVisualStripOrderIncludingWeekIndexWrapAround() {
        // Sat-to-Fri visual strip where dayIndex wraps from Sun(6) -> Mon(0)
        val satToFriStrip = listOf(
            DayModel(dayIndex = 5, shortName = "SAT", dateNumber = 19, hasClasses = false),
            DayModel(dayIndex = 6, shortName = "SUN", dateNumber = 20, hasClasses = true),
            DayModel(dayIndex = 0, shortName = "MON", dateNumber = 21, hasClasses = true),
            DayModel(dayIndex = 1, shortName = "TUE", dateNumber = 22, hasClasses = true),
            DayModel(dayIndex = 2, shortName = "WED", dateNumber = 23, hasClasses = true),
            DayModel(dayIndex = 3, shortName = "THU", dateNumber = 24, hasClasses = true),
            DayModel(dayIndex = 4, shortName = "FRI", dateNumber = 25, hasClasses = false)
        )

        // Forward transitions (including Sun(6) -> Mon(0) wrap-around)
        assertEquals(1, resolveDaySwitchDirection(satToFriStrip, initialDayIndex = 5, targetDayIndex = 6))
        assertEquals(1, resolveDaySwitchDirection(satToFriStrip, initialDayIndex = 6, targetDayIndex = 0))
        assertEquals(1, resolveDaySwitchDirection(satToFriStrip, initialDayIndex = 5, targetDayIndex = 4))

        // Backward transitions (including Mon(0) -> Sun(6) wrap-around)
        assertEquals(-1, resolveDaySwitchDirection(satToFriStrip, initialDayIndex = 0, targetDayIndex = 6))
        assertEquals(-1, resolveDaySwitchDirection(satToFriStrip, initialDayIndex = 4, targetDayIndex = 5))

        // Fallback when strip is empty or day index is missing
        assertEquals(1, resolveDaySwitchDirection(emptyList(), initialDayIndex = 1, targetDayIndex = 3))
        assertEquals(-1, resolveDaySwitchDirection(emptyList(), initialDayIndex = 4, targetDayIndex = 2))
    }

    @Test
    fun consumeHorizontalDayDragStep_stepsOneDayPreservesRemainderAndClampsEdges() {
        val threshold = 120f

        // Sub-threshold drag accumulates without switching
        val subStep = consumeHorizontalDayDragStep(accumulatedDragPx = -85f, thresholdPx = threshold, currentSlotIndex = 2, slotCount = 7)
        assertNull(subStep.first)
        assertEquals(-85f, subStep.second, 0.001f)

        // Swipe left past threshold advances 1 slot and preserves remainder
        val nextStep = consumeHorizontalDayDragStep(accumulatedDragPx = -135f, thresholdPx = threshold, currentSlotIndex = 2, slotCount = 7)
        assertEquals(3, nextStep.first)
        assertEquals(-15f, nextStep.second, 0.001f)

        // Swipe right past threshold moves back 1 slot and preserves remainder
        val prevStep = consumeHorizontalDayDragStep(accumulatedDragPx = 140f, thresholdPx = threshold, currentSlotIndex = 2, slotCount = 7)
        assertEquals(1, prevStep.first)
        assertEquals(20f, prevStep.second, 0.001f)

        // Boundary clamping at slot 0 and slot 6 resets accumulator to 0f
        val leftEdge = consumeHorizontalDayDragStep(accumulatedDragPx = 150f, thresholdPx = threshold, currentSlotIndex = 0, slotCount = 7)
        assertNull(leftEdge.first)
        assertEquals(0f, leftEdge.second, 0.001f)

        val rightEdge = consumeHorizontalDayDragStep(accumulatedDragPx = -150f, thresholdPx = threshold, currentSlotIndex = 6, slotCount = 7)
        assertNull(rightEdge.first)
        assertEquals(0f, rightEdge.second, 0.001f)

        // Invalid threshold / slot index / slot count guards
        assertEquals(null to 0f, consumeHorizontalDayDragStep(-200f, thresholdPx = 0f, currentSlotIndex = 2, slotCount = 7))
        assertEquals(null to 0f, consumeHorizontalDayDragStep(-200f, thresholdPx = threshold, currentSlotIndex = -1, slotCount = 7))
        assertEquals(null to 0f, consumeHorizontalDayDragStep(-200f, thresholdPx = threshold, currentSlotIndex = 0, slotCount = 1))
    }
}
