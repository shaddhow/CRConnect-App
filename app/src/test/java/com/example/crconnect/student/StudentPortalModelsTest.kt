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
}
