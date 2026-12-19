package com.example.crconnect.teacher

import com.example.crconnect.SessionManager
import com.example.crconnect.student.computeInitials
import java.io.File
import java.util.Locale

data class TeacherProfileModel(
    val name: String = "Teacher",
    val email: String = "",
    val teacherId: String = "--",
    val department: String = "Department of CSE, BUBT",
    val initials: String = "TC",
    val profileImageUrl: String = "",
    val assignedSections: List<String> = emptyList(),
    val activeSection: String = "",
    val assignedIntakes: String = ""
)

data class TeacherCandidateItem(
    val id: String,
    val name: String,
    val votes: Int,
    val manifesto: String = "",
    val imageUrl: String = "",
    val section: String = "",
    val dept: String = "",
    val colorHex: String = "#2563EB"
)

data class TeacherStudentItem(
    val uidKey: String,
    val firestoreId: String = "",
    val studentId: String,
    val name: String,
    val email: String = "",
    val intake: String = "",
    val section: String = "",
    val department: String = "",
    val profileImageUrl: String = "",
    val isCr: Boolean = false,
    val hasVoted: Boolean = false,
    val initials: String = computeInitials(name)
)

enum class StudentDirectoryFilter(val label: String) {
    ALL("All"),
    CR("CR"),
    VOTED("Voted"),
    PENDING("Pending")
}

enum class NoticeCategory(val label: String, val typeKey: String) {
    GENERAL("General", "GENERAL"),
    CT_QUIZ("CT / Quiz", "CT_QUIZ"),
    CLASS_CANCELLED("Class Cancelled", "CLASS_CANCELLED"),
    ROOM_CHANGE("Room Change", "ROOM_CHANGE"),
    URGENT("Urgent", "URGENT")
}

data class TeacherNoticeItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String = NoticeCategory.GENERAL.typeKey,
    val sender: String = "Teacher",
    val section: String = "",
    val timestamp: Long = 0L,
    val isPinned: Boolean = false
)

data class TeacherRoutineClassItem(
    val id: String,
    val day: String,
    val course: String,
    val faculty: String = "TBA",
    val room: String = "TBA",
    val startTime: String = "08:15 AM",
    val endTime: String = "09:45 AM",
    val isCancelledToday: Boolean = false
)

data class TeacherAuditLogItem(
    val id: String,
    val action: String,
    val adminName: String,
    val section: String,
    val timestamp: Long
)

data class TeacherPortalUiState(
    val selectedTab: Int = 0,
    val profile: TeacherProfileModel = TeacherProfileModel(),
    val themeMode: String = SessionManager.THEME_SYSTEM,

    // Election Gate & Timer
    val isGateOpen: Boolean = false,
    val isPaused: Boolean = false,
    val expiryTimeMs: Long = 0L,
    val remainingTimeMs: Long = 0L,
    val timerText: String = "00:00",
    val timerStatus: String = "Closed",

    // Candidates & Election Metrics
    val candidates: List<TeacherCandidateItem> = emptyList(),
    val totalVotes: Int = 0,
    val voterCount: Int = 0,
    val turnoutPct: Int = 0,
    val isGeneratingPdf: Boolean = false,

    // Student Directory
    val students: List<TeacherStudentItem> = emptyList(),
    val isLoadingStudents: Boolean = false,
    val studentSearchQuery: String = "",
    val studentFilter: StudentDirectoryFilter = StudentDirectoryFilter.ALL,

    // Classroom Notices & Section Routine
    val notices: List<TeacherNoticeItem> = emptyList(),
    val selectedRoutineDay: String = "SAT",
    val sectionRoutine: List<TeacherRoutineClassItem> = emptyList(),
    val auditLogs: List<TeacherAuditLogItem> = emptyList(),

    // App Update & Feedback
    val toastMessage: String? = null,
    val isUpdateAvailable: Boolean = false,
    val isForceUpdate: Boolean = false,
    val latestVersionName: String = "",
    val releaseNotes: String = "",
    val apkDownloadUrl: String = "",
    val updateUrl: String = "",
    val isDownloadingApk: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadedMb: Float = 0f,
    val totalMb: Float = 0f,
    val downloadedApkFile: File? = null,
    val updateErrorMessage: String? = null
)

private val CANDIDATE_PALETTE_HEX = listOf(
    "#2563EB",
    "#6C63FF",
    "#00C9A7",
    "#F59E0B",
    "#EC4899",
    "#8B5CF6"
)

internal fun candidateColorForIndex(index: Int): String {
    if (CANDIDATE_PALETTE_HEX.isEmpty()) return "#2563EB"
    val safeIdx = ((index % CANDIDATE_PALETTE_HEX.size) + CANDIDATE_PALETTE_HEX.size) % CANDIDATE_PALETTE_HEX.size
    return CANDIDATE_PALETTE_HEX[safeIdx]
}

internal fun sanitizeTeacherDepartment(dept: String?): String {
    if (dept.isNullOrBlank() || dept.trim() == "--") return "CSE"
    val normalized = dept.trim().uppercase(Locale.US)
    return when {
        normalized.contains("CSE") || normalized.contains("COMPUTER SCIENCE") -> "CSE"
        normalized.contains("EEE") || normalized.contains("ELECTRICAL") -> "EEE"
        normalized.contains("BBA") || normalized.contains("BUSINESS") -> "BBA"
        normalized.contains("ENG") || normalized.contains("ENGLISH") -> "ENG"
        normalized.contains("LAW") || normalized.contains("JUSTICE") -> "LAW"
        normalized.contains("TEXTILE") || normalized == "TE" || normalized.contains(" TE ") -> "TE"
        normalized.contains("CIVIL") || normalized == "CE" || normalized.contains(" CE ") -> "CE"
        normalized.contains("DATA SCIENCE") || normalized.contains("DSE") -> "DSE"
        normalized.contains("MATH") || normalized.contains("MNS") || normalized.contains("STAT") -> "MNS"
        normalized.contains("ECO") || normalized.contains("ECONOMICS") -> "ECO"
        normalized.contains("ACC") || normalized.contains("ACCOUNTING") -> "ACC"
        normalized.contains("FIN") || normalized.contains("FINANCE") -> "FIN"
        normalized.contains("MGT") || normalized.contains("MANAGEMENT") -> "MGT"
        normalized.contains("MKT") || normalized.contains("MARKETING") -> "MKT"
        else -> {
            val clean = dept.trim().replace(Regex("[^a-zA-Z0-9_]"), "_")
            clean.ifBlank { "CSE" }
        }
    }
}

internal fun sanitizeTeacherSection(sec: String?): String {
    if (sec.isNullOrBlank()) return ""
    val trimmed = sec.trim()
    if (trimmed == "--" || trimmed.equals("5A", ignoreCase = true)) return ""
    val stripped = trimmed.replace(Regex("(?i)^section\\s*|^sec\\.?\\s*"), "").trim()
    return stripped.replace(Regex("[^a-zA-Z0-9_]"), "_")
}

internal fun parseAssignedList(raw: String?): List<String> {
    if (raw.isNullOrBlank() || raw.trim() == "--") return emptyList()
    val result = mutableListOf<String>()
    raw.split(Regex("[,;\\s]+")).forEach { token ->
        val clean = sanitizeTeacherSection(token)
        if (clean.isNotBlank() && result.none { it.equals(clean, ignoreCase = true) }) {
            result.add(clean)
        }
    }
    return result
}

internal fun isStudentMatchingTeacherIntake(teacherIntakesRaw: String?, studentIntakeRaw: String?): Boolean {
    val teacherTokens = parseAssignedList(teacherIntakesRaw)
    if (teacherTokens.isEmpty()) return false
    if (studentIntakeRaw.isNullOrBlank() || studentIntakeRaw.trim() == "--") return false
    val cleanStudent = studentIntakeRaw.trim()
        .replace(Regex("(?i)^intake\\s*|^int\\.?\\s*"), "")
        .trim()
    if (cleanStudent.isBlank()) return false
    return teacherTokens.any { it.equals(cleanStudent, ignoreCase = true) }
}

internal fun filterTeacherStudents(
    students: List<TeacherStudentItem>,
    query: String,
    filter: StudentDirectoryFilter
): List<TeacherStudentItem> {
    val q = query.trim().lowercase(Locale.ROOT)
    return students.filter { student ->
        val matchesFilter = when (filter) {
            StudentDirectoryFilter.ALL -> true
            StudentDirectoryFilter.CR -> student.isCr
            StudentDirectoryFilter.VOTED -> student.hasVoted
            StudentDirectoryFilter.PENDING -> !student.hasVoted
        }
        val matchesQuery = q.isEmpty() ||
            student.name.lowercase(Locale.ROOT).contains(q) ||
            student.studentId.lowercase(Locale.ROOT).contains(q) ||
            student.email.lowercase(Locale.ROOT).contains(q)
        matchesFilter && matchesQuery
    }
}

internal fun computeElectionTurnoutPct(
    voterCount: Int,
    totalVotes: Int,
    enrolledStudentCount: Int
): Int {
    val effectiveVotes = maxOf(voterCount, totalVotes, 0)
    if (effectiveVotes == 0) return 0
    val denominator = when {
        enrolledStudentCount > 0 -> maxOf(enrolledStudentCount, effectiveVotes)
        else -> maxOf(effectiveVotes, 40)
    }
    return ((effectiveVotes * 100) / denominator).coerceIn(0, 100)
}

internal fun detectElectionTieCandidates(
    candidates: List<TeacherCandidateItem>
): List<TeacherCandidateItem> {
    if (candidates.size < 2) return emptyList()
    val topVotes = candidates.maxOfOrNull { it.votes } ?: 0
    if (topVotes <= 0) return emptyList()
    val tied = candidates.filter { it.votes == topVotes }
    return if (tied.size >= 2) tied else emptyList()
}

internal fun formatCountdownMmSs(remainingMs: Long): String {
    if (remainingMs <= 0L) return "00:00"
    val totalSeconds = remainingMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

internal fun computeExpandableNavWeights(
    tabCount: Int,
    selectedTab: Int,
    activeWeight: Float = 1.65f,
    inactiveWeight: Float = 1.0f
): List<Float> {
    if (tabCount <= 0) return emptyList()
    val safeSelected = selectedTab.coerceIn(0, tabCount - 1)
    val safeActive = activeWeight.coerceAtLeast(1f)
    val safeInactive = inactiveWeight.coerceAtLeast(0.5f)
    return List(tabCount) { idx -> if (idx == safeSelected) safeActive else safeInactive }
}
