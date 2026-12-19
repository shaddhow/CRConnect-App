package com.example.crconnect.student.notifications

import com.example.crconnect.student.RoutineRepository
import com.example.crconnect.student.StudentPortalUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RoutineNotificationHelperTest {

    @Test
    fun computeNextWeeklyTriggerMillis_schedulesSameDayWhenStillInFuture() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 16, 8, 0, 0) // Wednesday 08:00
            set(Calendar.MILLISECOND, 0)
        }
        val trigger = RoutineNotificationHelper.computeNextWeeklyTriggerMillis(
            targetDayOfWeek = Calendar.WEDNESDAY,
            hourOfDay = 9,
            minute = 0,
            offsetMinutes = -15,
            nowMillis = now.timeInMillis
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }
        assertEquals(Calendar.WEDNESDAY, result.get(Calendar.DAY_OF_WEEK))
        assertEquals(16, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(45, result.get(Calendar.MINUTE))
    }

    @Test
    fun computeNextWeeklyTriggerMillis_rollsOverNextWeekWhenAlreadyPassed() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 16, 9, 0, 0) // Wednesday 09:00
            set(Calendar.MILLISECOND, 0)
        }
        val trigger = RoutineNotificationHelper.computeNextWeeklyTriggerMillis(
            targetDayOfWeek = Calendar.WEDNESDAY,
            hourOfDay = 9,
            minute = 0,
            offsetMinutes = -15, // 08:45 already passed
            nowMillis = now.timeInMillis
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }
        assertEquals(Calendar.WEDNESDAY, result.get(Calendar.DAY_OF_WEEK))
        assertEquals(23, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(45, result.get(Calendar.MINUTE))
    }

    @Test
    fun computeNextWeeklyTriggerMillis_handlesUpcomingDifferentDayAcrossWeekBoundary() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 18, 10, 0, 0) // Friday 10:00
            set(Calendar.MILLISECOND, 0)
        }
        val trigger = RoutineNotificationHelper.computeNextWeeklyTriggerMillis(
            targetDayOfWeek = Calendar.SUNDAY,
            hourOfDay = 8,
            minute = 30,
            offsetMinutes = -10,
            nowMillis = now.timeInMillis
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }
        assertEquals(Calendar.SUNDAY, result.get(Calendar.DAY_OF_WEEK))
        assertEquals(20, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(20, result.get(Calendar.MINUTE))
    }

    @Test
    fun formatReminderTitle_usesDynamicMinutesAndStripsFaculty() {
        assertEquals("Class in 10 mins: CSE 301", RoutineNotificationHelper.formatReminderTitle("CSE 301 (NAA)", 10))
        assertEquals("Class in 30 mins: MAT 211", RoutineNotificationHelper.formatReminderTitle("MAT 211", 30))
        assertEquals("Class in 1 mins: CSE 101", RoutineNotificationHelper.formatReminderTitle("CSE 101", 0))
    }

    @Test
    fun computeClassNotificationId_distinguishesSameCourseDifferentSlots() {
        val id1 = RoutineNotificationHelper.computeClassNotificationId("CSE 301 (NAA)", "08:15 AM - 09:45 AM")
        val id2 = RoutineNotificationHelper.computeClassNotificationId("CSE 301 (NAA)", "01:30 PM - 03:00 PM")
        assertNotEquals(id1, id2)
    }

    @Test
    fun weekKeySortOrder_sortsWeeksNumericallyAcrossDoubleDigitsAndYears() {
        assertTrue(RoutineRepository.weekKeySortOrder("2026_W10") > RoutineRepository.weekKeySortOrder("2026_W9"))
        assertTrue(RoutineRepository.weekKeySortOrder("2026_W10") > RoutineRepository.weekKeySortOrder("2026_W09"))
        assertTrue(RoutineRepository.weekKeySortOrder("2027_W01") > RoutineRepository.weekKeySortOrder("2026_W52"))
        assertEquals(0, RoutineRepository.weekKeySortOrder("invalid"))
        assertEquals(0, RoutineRepository.weekKeySortOrder(""))
    }

    @Test
    fun uiStateDefaultReceiptId_isNotHardcoded() {
        val state = StudentPortalUiState()
        assertEquals("", state.receiptId)
    }
}
