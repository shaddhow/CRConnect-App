package com.example.crconnect.student

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StudentPortalModelsTest {

    @Test
    fun resolveDisplayAdvisorName_handlesValidBlankAndPlaceholder() {
        assertEquals("Dr. Rahman", resolveDisplayAdvisorName("  Dr. Rahman  "))
        assertEquals("Not Set", resolveDisplayAdvisorName(""))
        assertEquals("Not Set", resolveDisplayAdvisorName("   "))
        assertEquals("Not Set", resolveDisplayAdvisorName("--"))
        assertEquals("Not Set", resolveDisplayAdvisorName(" -- "))
    }

    @Test
    fun resolveDisplayAdvisorEmail_handlesValidBlankAndPlaceholder() {
        assertEquals("advisor@bubt.edu.bd", resolveDisplayAdvisorEmail(" advisor@bubt.edu.bd "))
        assertEquals("Not Set", resolveDisplayAdvisorEmail(""))
        assertEquals("Not Set", resolveDisplayAdvisorEmail("   "))
        assertEquals("Not Set", resolveDisplayAdvisorEmail("--"))
    }

    @Test
    fun userProfileModel_defaultsDoNotHardcodeSpecificAdvisor() {
        val profile = UserProfileModel()
        assertEquals("--", profile.advisorName)
        assertEquals("--", profile.advisorEmail)
        assertEquals("Not Set", resolveDisplayAdvisorName(profile.advisorName))
        assertEquals("Not Set", resolveDisplayAdvisorEmail(profile.advisorEmail))
        assertFalse(profile.advisorName.contains("Nasrin", ignoreCase = true))
    }

    @Test
    fun manualCoursesConstants_areStableAndNonBlank() {
        assertEquals("manual_courses_prefs", MANUAL_COURSES_PREFS)
        assertEquals("manual_courses_list", KEY_MANUAL_COURSES)
    }

    @Test
    fun normalizeCourseCode_stripsFacultyAndTitles() {
        assertEquals("CSE 301", normalizeCourseCode("CSE 301 (NAA)"))
        assertEquals("CSE 305", normalizeCourseCode("cse 305 · Database Systems"))
        assertEquals("MAT 211", normalizeCourseCode("MAT   211 - Numerical Methods"))
        assertEquals("EEE 101", normalizeCourseCode("EEE 101: Circuits"))
        assertEquals("", normalizeCourseCode("   "))
    }

    @Test
    fun computeUniqueCoursesCount_deduplicatesAcrossDaysAndFormats() {
        val classMap = mapOf(
            0 to listOf(
                ClassModel(id = "1", timeSlot = "08:15 AM - 09:45 AM", courseName = "CSE 301 (NAA)", room = "Room 401"),
                ClassModel(id = "2", timeSlot = "10:00 AM - 11:30 AM", courseName = "CSE 305 · Database", room = "Room 402")
            ),
            2 to listOf(
                ClassModel(id = "3", timeSlot = "08:15 AM - 09:45 AM", courseName = "cse 301 (MJ)", room = "Room 401"),
                ClassModel(id = "4", timeSlot = "11:45 AM - 01:15 PM", courseName = "   ", room = "Room 403")
            )
        )
        assertEquals(2, computeUniqueCoursesCount(classMap))
        assertEquals(0, computeUniqueCoursesCount(emptyMap()))
    }

    @Test
    fun computeInitials_handlesMultiSingleAndBlankNames() {
        assertEquals("AR", computeInitials("Arif Rahman"))
        assertEquals("AR", computeInitials("  Arif   Rahman  Khan "))
        assertEquals("SH", computeInitials("Shadman"))
        assertEquals("A", computeInitials("a"))
        assertEquals("ST", computeInitials("   "))
    }

    @Test
    fun parseClassTimeRange_parsesExplicitAndImplicitEndTimes() {
        val explicit = parseClassTimeRange("08:15 AM - 09:45 AM")
        assertEquals("08:15", explicit.startHour)
        assertEquals("AM", explicit.startAmPm)
        assertEquals("09:45", explicit.endHour)
        assertEquals("AM", explicit.endAmPm)
        assertEquals("08:15 AM – 09:45 AM", explicit.fullFormattedRange)

        val enDash = parseClassTimeRange("01:30 PM – 03:00 PM")
        assertEquals("01:30 PM – 03:00 PM", enDash.fullFormattedRange)

        val singleStart = parseClassTimeRange("11:00 AM")
        assertEquals("11:00", singleStart.startHour)
        assertEquals("12:30", singleStart.endHour)
        assertEquals("PM", singleStart.endAmPm)
    }

    @Test
    fun getDayOffsetFromSunday_mapsBUBTWeekOrderCorrectly() {
        assertEquals(0, getDayOffsetFromSunday(1)) // Sunday
        assertEquals(1, getDayOffsetFromSunday(2)) // Monday
        assertEquals(2, getDayOffsetFromSunday(3)) // Tuesday
        assertEquals(3, getDayOffsetFromSunday(4)) // Wednesday
        assertEquals(4, getDayOffsetFromSunday(5)) // Thursday
        assertEquals(5, getDayOffsetFromSunday(6)) // Friday
        assertEquals(6, getDayOffsetFromSunday(0)) // Saturday
        assertEquals(9, getDayOffsetFromSunday(9)) // Fallback
    }

    @Test
    fun calculateAttendanceTargetAdvice_handlesSafeBoundaryAndRecovery() {
        val empty = calculateAttendanceTargetAdvice(attended = 0, total = 0)
        assertEquals(true, empty.isSafe)
        assertEquals("Awaiting first class", empty.summaryText)

        val exact75 = calculateAttendanceTargetAdvice(attended = 3, total = 4)
        assertEquals(true, exact75.isSafe)
        assertEquals(0, exact75.safeToMissCount)
        assertEquals("On track · Attend next to stay ≥75%", exact75.summaryText)

        val safeOne = calculateAttendanceTargetAdvice(attended = 4, total = 4)
        assertEquals(true, safeOne.isSafe)
        assertEquals(1, safeOne.safeToMissCount)
        assertEquals("Safe to miss 1 class", safeOne.summaryText)

        val safeTwo = calculateAttendanceTargetAdvice(attended = 6, total = 6)
        assertEquals(true, safeTwo.isSafe)
        assertEquals(2, safeTwo.safeToMissCount)
        assertEquals("Safe to miss 2 classes", safeTwo.summaryText)

        val needOne = calculateAttendanceTargetAdvice(attended = 2, total = 3)
        assertEquals(false, needOne.isSafe)
        assertEquals(1, needOne.mustAttendCount)
        assertEquals("Attend next 1 class for 75%", needOne.summaryText)

        val needFour = calculateAttendanceTargetAdvice(attended = 2, total = 4)
        assertEquals(false, needFour.isSafe)
        assertEquals(4, needFour.mustAttendCount)
        assertEquals("Attend next 4 classes for 75%", needFour.summaryText)

        val negativeInput = calculateAttendanceTargetAdvice(attended = -1, total = 5)
        assertEquals(true, negativeInput.isSafe)
        assertEquals("Awaiting first class", negativeInput.summaryText)
    }

    @Test
    fun resolveClassTimingStatus_respectsSatToFriWeekOrderAndWeekOffset() {
        // On Saturday (todayDayIndex = 0) at 09:30 AM (570 mins):
        // Sunday (dayIndex = 1) must be FUTURE, not PAST
        assertEquals(
            ClassTimingStatus.FUTURE,
            resolveClassTimingStatus(dayIndex = 1, todayDayIndex = 0, currentMinutes = 570, startMins = 495, endMins = 585, weekOffset = 0)
        )
        // Same-day timing checks
        assertEquals(
            ClassTimingStatus.FUTURE,
            resolveClassTimingStatus(dayIndex = 0, todayDayIndex = 0, currentMinutes = 480, startMins = 495, endMins = 585, weekOffset = 0)
        )
        assertEquals(
            ClassTimingStatus.LIVE_NOW,
            resolveClassTimingStatus(dayIndex = 0, todayDayIndex = 0, currentMinutes = 510, startMins = 495, endMins = 585, weekOffset = 0)
        )
        assertEquals(
            ClassTimingStatus.PAST,
            resolveClassTimingStatus(dayIndex = 0, todayDayIndex = 0, currentMinutes = 600, startMins = 495, endMins = 585, weekOffset = 0)
        )
        // Earlier day in same week is PAST; weekOffset > 0 is FUTURE; weekOffset < 0 is PAST
        assertEquals(
            ClassTimingStatus.PAST,
            resolveClassTimingStatus(dayIndex = 0, todayDayIndex = 2, currentMinutes = 500, startMins = 495, endMins = 585, weekOffset = 0)
        )
        assertEquals(
            ClassTimingStatus.FUTURE,
            resolveClassTimingStatus(dayIndex = 0, todayDayIndex = 2, currentMinutes = 500, startMins = 495, endMins = 585, weekOffset = 1)
        )
        assertEquals(
            ClassTimingStatus.PAST,
            resolveClassTimingStatus(dayIndex = 5, todayDayIndex = 2, currentMinutes = 500, startMins = 495, endMins = 585, weekOffset = -1)
        )
    }
}
