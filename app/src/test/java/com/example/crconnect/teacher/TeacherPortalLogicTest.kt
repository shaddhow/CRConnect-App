package com.example.crconnect.teacher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeacherPortalLogicTest {

    @Test
    fun sanitizeTeacherDepartment_mapsAllSupportedDepartmentsAndFallbacks() {
        assertEquals("CSE", sanitizeTeacherDepartment("Department of CSE, BUBT"))
        assertEquals("CSE", sanitizeTeacherDepartment("Computer Science & Engineering"))
        assertEquals("EEE", sanitizeTeacherDepartment("Electrical & Electronic Engineering"))
        assertEquals("BBA", sanitizeTeacherDepartment("Business Administration"))
        assertEquals("ENG", sanitizeTeacherDepartment("Dept. of English"))
        assertEquals("LAW", sanitizeTeacherDepartment("Law & Justice"))
        assertEquals("DSE", sanitizeTeacherDepartment("Data Science"))
        assertEquals("CSE", sanitizeTeacherDepartment(null))
        assertEquals("CSE", sanitizeTeacherDepartment(""))
        assertEquals("CSE", sanitizeTeacherDepartment("--"))
        assertEquals("ARCH", sanitizeTeacherDepartment("ARCH"))
    }

    @Test
    fun sanitizeTeacherSection_stripsPrefixesAndRejectsPlaceholders() {
        assertEquals("6", sanitizeTeacherSection("Section 6"))
        assertEquals("7", sanitizeTeacherSection("Sec. 7"))
        assertEquals("12_B", sanitizeTeacherSection("sec 12-B"))
        assertEquals("", sanitizeTeacherSection(null))
        assertEquals("", sanitizeTeacherSection("   "))
        assertEquals("", sanitizeTeacherSection("--"))
        assertEquals("", sanitizeTeacherSection("5A"))
    }

    @Test
    fun parseAssignedList_deduplicatesAndHandlesMultipleDelimiters() {
        assertEquals(listOf("6", "7", "8"), parseAssignedList("Section 6, Sec. 7; 8, 6"))
        assertEquals(listOf("55", "56"), parseAssignedList("55 56 55"))
        assertTrue(parseAssignedList(null).isEmpty())
        assertTrue(parseAssignedList("--").isEmpty())
        assertTrue(parseAssignedList("  , ; ").isEmpty())
    }

    @Test
    fun isStudentMatchingTeacherIntake_matchesCleanlyAndRejectsMissingOrInvalid() {
        assertTrue(isStudentMatchingTeacherIntake("54, 55", "55"))
        assertTrue(isStudentMatchingTeacherIntake("55", "Intake 55"))
        assertTrue(isStudentMatchingTeacherIntake("55; 56", "Int. 56"))
        assertFalse(isStudentMatchingTeacherIntake("55", "54"))
        assertFalse(isStudentMatchingTeacherIntake("", "55"))
        assertFalse(isStudentMatchingTeacherIntake(null, "55"))
        assertFalse(isStudentMatchingTeacherIntake("55", null))
        assertFalse(isStudentMatchingTeacherIntake("55", "--"))
    }

    @Test
    fun filterTeacherStudents_filtersByRoleVoteStatusAndSearchQuery() {
        val s1 = TeacherStudentItem(
            uidKey = "u1",
            studentId = "22234103101",
            name = "Arif Hossain",
            email = "arif@cse.bubt.edu.bd",
            isCr = true,
            hasVoted = true
        )
        val s2 = TeacherStudentItem(
            uidKey = "u2",
            studentId = "22234103102",
            name = "Nusrat Jahan",
            email = "nusrat@cse.bubt.edu.bd",
            isCr = false,
            hasVoted = false
        )
        val s3 = TeacherStudentItem(
            uidKey = "u3",
            studentId = "22234103103",
            name = "Tanvir Ahmed",
            email = "tanvir@cse.bubt.edu.bd",
            isCr = false,
            hasVoted = true
        )
        val all = listOf(s1, s2, s3)

        assertEquals(3, filterTeacherStudents(all, "", StudentDirectoryFilter.ALL).size)
        assertEquals(listOf(s1), filterTeacherStudents(all, "", StudentDirectoryFilter.CR))
        assertEquals(listOf(s1, s3), filterTeacherStudents(all, "", StudentDirectoryFilter.VOTED))
        assertEquals(listOf(s2), filterTeacherStudents(all, "", StudentDirectoryFilter.PENDING))

        // Query search by partial ID, name, or email combined with filter
        assertEquals(listOf(s2), filterTeacherStudents(all, "3102", StudentDirectoryFilter.ALL))
        assertEquals(listOf(s3), filterTeacherStudents(all, "tanvir@", StudentDirectoryFilter.VOTED))
        assertTrue(filterTeacherStudents(all, "nusrat", StudentDirectoryFilter.VOTED).isEmpty())
    }

    @Test
    fun computeElectionTurnoutPct_handlesZeroEnrolledOverflowAndEmptyVotes() {
        assertEquals(0, computeElectionTurnoutPct(voterCount = 0, totalVotes = 0, enrolledStudentCount = 40))
        assertEquals(50, computeElectionTurnoutPct(voterCount = 20, totalVotes = 20, enrolledStudentCount = 40))
        // More votes than currently loaded student list clamps cleanly to 100%
        assertEquals(100, computeElectionTurnoutPct(voterCount = 25, totalVotes = 25, enrolledStudentCount = 10))
        // Fallback denominator when student directory hasn't loaded yet
        assertEquals(25, computeElectionTurnoutPct(voterCount = 10, totalVotes = 10, enrolledStudentCount = 0))
    }

    @Test
    fun detectElectionTieCandidates_detectsTopTiesAndIgnoresZeroOrClearWinner() {
        val zeroA = TeacherCandidateItem(id = "1", name = "A", votes = 0)
        val zeroB = TeacherCandidateItem(id = "2", name = "B", votes = 0)
        assertTrue(detectElectionTieCandidates(listOf(zeroA, zeroB)).isEmpty())

        val clearWinner = listOf(
            TeacherCandidateItem(id = "1", name = "A", votes = 18),
            TeacherCandidateItem(id = "2", name = "B", votes = 12),
            TeacherCandidateItem(id = "3", name = "C", votes = 12)
        )
        assertTrue(detectElectionTieCandidates(clearWinner).isEmpty())

        val tiedTop = listOf(
            TeacherCandidateItem(id = "1", name = "A", votes = 15),
            TeacherCandidateItem(id = "2", name = "B", votes = 15),
            TeacherCandidateItem(id = "3", name = "C", votes = 7)
        )
        assertEquals(2, detectElectionTieCandidates(tiedTop).size)
    }

    @Test
    fun formatCountdownAndExpandableNavWeights_handleBoundariesAndInvalidValues() {
        assertEquals("00:00", formatCountdownMmSs(0L))
        assertEquals("00:00", formatCountdownMmSs(-5000L))
        assertEquals("15:00", formatCountdownMmSs(15 * 60 * 1000L))
        assertEquals("01:09", formatCountdownMmSs(69_400L))

        val weights = computeExpandableNavWeights(tabCount = 4, selectedTab = 2, activeWeight = 1.72f, inactiveWeight = 1.0f)
        assertEquals(listOf(1.0f, 1.0f, 1.72f, 1.0f), weights)
        assertEquals(listOf(1.72f, 1.0f, 1.0f, 1.0f), computeExpandableNavWeights(4, -5, 1.72f, 1.0f))
        assertEquals(listOf(1.0f, 1.0f, 1.0f, 1.72f), computeExpandableNavWeights(4, 99, 1.72f, 1.0f))
        assertTrue(computeExpandableNavWeights(0, 0).isEmpty())
    }
}
