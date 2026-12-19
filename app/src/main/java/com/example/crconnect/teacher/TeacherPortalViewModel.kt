package com.example.crconnect.teacher

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crconnect.BuildConfig
import com.example.crconnect.PdfReadyBottomSheet
import com.example.crconnect.PdfReportGenerator
import com.example.crconnect.ProfileImageCacheHelper
import com.example.crconnect.SessionManager
import com.example.crconnect.core.utils.AppUpdateHelper
import com.example.crconnect.student.computeInitials
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale

class TeacherPortalViewModel : ViewModel() {

    companion object {
        private const val TAG = "TeacherPortalVM"
        private const val RTDB_URL = "https://crconnect-58521-default-rtdb.firebaseio.com"
        private const val GITHUB_LATEST_RELEASE_API = "https://api.github.com/repos/shaddhow/CRConnect-App/releases/latest"
    }

    private val _uiState = MutableStateFlow(TeacherPortalUiState())
    val uiState: StateFlow<TeacherPortalUiState> = _uiState.asStateFlow()

    private var dbRef: DatabaseReference? = null
    private var appContext: Context? = null
    private var isInitialized = false

    private var gateControlRef: DatabaseReference? = null
    private var gateControlListener: ValueEventListener? = null

    private var candidatesRef: DatabaseReference? = null
    private var candidatesListener: ValueEventListener? = null

    private var votersRef: DatabaseReference? = null
    private var votersListener: ValueEventListener? = null

    private var noticesRef: DatabaseReference? = null
    private var noticesListener: ValueEventListener? = null

    private var routineRef: DatabaseReference? = null
    private var routineListener: ValueEventListener? = null

    private var auditLogsRef: com.google.firebase.database.Query? = null
    private var auditLogsListener: ValueEventListener? = null

    private var liveProfileRef: DatabaseReference? = null
    private var liveProfileListener: ValueEventListener? = null

    private val timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var currentVotedKeySet: Set<String> = emptySet()

    fun initSession(context: Context) {
        if (isInitialized) return
        isInitialized = true
        appContext = context.applicationContext

        val session = SessionManager(context)
        dbRef = FirebaseDatabase.getInstance(RTDB_URL).getReference("crconnect_db")

        val authUser = FirebaseAuth.getInstance().currentUser
        val email = authUser?.email?.takeIf { it.isNotBlank() } ?: session.userEmail
        val rawName = session.userName.takeIf {
            it.isNotBlank() && !it.equals("User", ignoreCase = true) && !it.equals("Test Teacher (Dev)", ignoreCase = true)
        } ?: authUser?.displayName?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").replaceFirstChar { it.titlecase(Locale.ROOT) }.ifBlank { "Teacher" }

        val teacherId = session.userID.takeIf { it.isNotBlank() && it != "--" && it != "T1001" }
            ?: email.substringBefore("@").takeIf { it.isNotBlank() }
            ?: authUser?.uid?.take(6)?.uppercase(Locale.US)
            ?: "T100"

        val dept = session.userDept.takeIf { it.isNotBlank() && it != "--" } ?: "Department of CSE, BUBT"
        val parsedSections = parseAssignedList(session.assignedSections).ifEmpty {
            parseAssignedList(session.assignedSection)
        }
        val activeSec = sanitizeTeacherSection(session.assignedSection).takeIf {
            it.isNotBlank() && (parsedSections.isEmpty() || parsedSections.any { s -> s.equals(it, ignoreCase = true) })
        } ?: parsedSections.firstOrNull().orEmpty()

        val rawIntakes = session.assignedIntakes.takeIf { it.isNotBlank() && it != "--" }
            ?: session.userIntake.takeIf { it.isNotBlank() && it != "--" }
            ?: ""

        if (activeSec.isNotBlank()) session.setAssignedSection(activeSec)
        if (parsedSections.isNotEmpty()) session.setAssignedSections(parsedSections.joinToString(", "))

        val localAvatar = ProfileImageCacheHelper.getValidLocalProfilePath(
            context,
            teacherId,
            email,
            authUser?.uid
        )
        val photoUrl = session.profileImageUrl.ifBlank { localAvatar.orEmpty() }
        if (session.profileImageUrl.isBlank() && !localAvatar.isNullOrBlank()) {
            session.setProfileImageUrl(localAvatar)
        }

        val profileModel = TeacherProfileModel(
            name = rawName,
            email = email,
            teacherId = teacherId,
            department = dept,
            initials = computeInitials(rawName),
            profileImageUrl = photoUrl,
            assignedSections = parsedSections,
            activeSection = activeSec,
            assignedIntakes = rawIntakes
        )

        _uiState.update {
            it.copy(
                profile = profileModel,
                themeMode = session.teacherThemeMode,
                selectedRoutineDay = todayDayCode()
            )
        }

        if (photoUrl.isNotBlank() && (photoUrl.startsWith("http") || photoUrl.startsWith("content:") || photoUrl.startsWith("data:") || photoUrl.contains("base64,"))) {
            ProfileImageCacheHelper.saveAndCacheProfileImage(context, photoUrl, teacherId, email, authUser?.uid) { cached ->
                if (cached.isNotBlank() && cached != photoUrl) {
                    session.setProfileImageUrl(cached)
                    _uiState.update { s -> s.copy(profile = s.profile.copy(profileImageUrl = cached)) }
                }
            }
        }

        syncCanonicalTeacherProfile(profileModel)
        attachLiveTeacherProfileListener(context)
        attachSectionListeners(dept, activeSec, rawIntakes)
        startTimerLoop()
        checkForAppUpdates(context, forceCheck = false)
    }

    private fun canonicalUserKey(profile: TeacherProfileModel = _uiState.value.profile): String {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (!uid.isNullOrBlank()) return uid
        val cleanId = profile.teacherId.replace(Regex("[^a-zA-Z0-9_]"), "_")
        if (cleanId.isNotBlank() && cleanId != "--") return cleanId
        return profile.email.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "teacher_admin" }
    }

    private fun syncCanonicalTeacherProfile(profile: TeacherProfileModel) {
        val key = canonicalUserKey(profile)
        val sectionsCsv = profile.assignedSections.joinToString(", ")
        val userMap = mapOf<String, Any>(
            "name" to profile.name,
            "email" to profile.email,
            "id" to profile.teacherId,
            "role" to "Teacher/Admin",
            "dept" to profile.department,
            "department" to profile.department,
            "assignedSection" to profile.activeSection,
            "assignedSections" to sectionsCsv,
            "intake" to profile.assignedIntakes,
            "assignedIntakes" to profile.assignedIntakes
        )
        dbRef?.child("users")?.child(key)?.updateChildren(userMap)
        try {
            FirebaseFirestore.getInstance().collection("users").document(key).set(userMap, SetOptions.merge())
        } catch (e: Exception) {
            Log.w(TAG, "Firestore profile merge skipped: ${e.message}")
        }
    }

    private fun attachLiveTeacherProfileListener(context: Context) {
        val key = canonicalUserKey()
        liveProfileListener?.let { liveProfileRef?.removeEventListener(it) }
        liveProfileRef = dbRef?.child("users")?.child(key)
        liveProfileListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val session = SessionManager(context)
                val dbName = snapshot.child("name").getValue(String::class.java).orEmpty()
                val dbDept = (snapshot.child("dept").getValue(String::class.java)
                    ?: snapshot.child("department").getValue(String::class.java)).orEmpty()
                val dbSecs = snapshot.child("assignedSections").getValue(String::class.java)
                    ?: snapshot.child("assignedSection").getValue(String::class.java)
                val dbIntakes = snapshot.child("assignedIntakes").getValue(String::class.java)
                    ?: snapshot.child("intake").getValue(String::class.java)
                val dbImg = snapshot.child("profileImageUrl").getValue(String::class.java).orEmpty()

                _uiState.update { state ->
                    val current = state.profile
                    val updatedName = if (dbName.isNotBlank() && !dbName.equals("User", true)) dbName else current.name
                    val updatedDept = if (dbDept.isNotBlank() && dbDept != "--") dbDept else current.department
                    val parsedSecs = if (!dbSecs.isNullOrBlank() && dbSecs != "--") parseAssignedList(dbSecs) else current.assignedSections
                    val updatedActive = when {
                        current.activeSection.isNotBlank() && parsedSecs.any { it.equals(current.activeSection, true) } -> current.activeSection
                        parsedSecs.isNotEmpty() -> parsedSecs.first()
                        else -> ""
                    }
                    val updatedIntakes = if (dbIntakes != null && dbIntakes != "--") dbIntakes else current.assignedIntakes

                    session.setUserDept(updatedDept)
                    session.setAssignedSections(parsedSecs.joinToString(", "))
                    session.setAssignedSection(updatedActive)
                    session.setAssignedIntakes(updatedIntakes)

                    state.copy(
                        profile = current.copy(
                            name = updatedName,
                            initials = computeInitials(updatedName),
                            department = updatedDept,
                            assignedSections = parsedSecs,
                            activeSection = updatedActive,
                            assignedIntakes = updatedIntakes
                        )
                    )
                }

                if (dbImg.isNotBlank() && dbImg != _uiState.value.profile.profileImageUrl) {
                    val p = _uiState.value.profile
                    ProfileImageCacheHelper.saveAndCacheProfileImage(
                        context,
                        dbImg,
                        p.teacherId,
                        p.email,
                        FirebaseAuth.getInstance().currentUser?.uid
                    ) { cached ->
                        val finalImg = cached.ifBlank { dbImg }
                        session.setProfileImageUrl(finalImg)
                        _uiState.update { s -> s.copy(profile = s.profile.copy(profileImageUrl = finalImg)) }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        liveProfileRef?.addValueEventListener(liveProfileListener as ValueEventListener)
    }

    fun selectTab(tabIndex: Int) {
        val clamped = tabIndex.coerceIn(0, 3)
        _uiState.update { it.copy(selectedTab = clamped) }
        if (clamped == 2) {
            refreshSectionStudents()
        }
    }

    fun selectRoutineDay(dayCode: String) {
        _uiState.update { it.copy(selectedRoutineDay = dayCode) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun setStudentSearchQuery(query: String) {
        _uiState.update { it.copy(studentSearchQuery = query) }
    }

    fun setStudentFilter(filter: StudentDirectoryFilter) {
        _uiState.update { it.copy(studentFilter = filter) }
    }

    fun setThemeMode(context: Context, mode: String) {
        SessionManager(context).setTeacherThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    // ══════════════════════════════════════════════════════════════
    // SECTION & INTAKE SWITCHING
    // ══════════════════════════════════════════════════════════════
    fun switchActiveSection(context: Context, rawSection: String) {
        val cleanSec = sanitizeTeacherSection(rawSection)
        if (cleanSec.isBlank() || cleanSec.equals(_uiState.value.profile.activeSection, ignoreCase = true)) return

        val session = SessionManager(context)
        session.setAssignedSection(cleanSec)

        val updatedProfile = _uiState.value.profile.let { current ->
            val merged = if (current.assignedSections.any { it.equals(cleanSec, true) }) {
                current.assignedSections
            } else {
                current.assignedSections + cleanSec
            }
            session.setAssignedSections(merged.joinToString(", "))
            current.copy(activeSection = cleanSec, assignedSections = merged)
        }

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                candidates = emptyList(),
                students = emptyList(),
                notices = emptyList(),
                sectionRoutine = emptyList(),
                totalVotes = 0,
                voterCount = 0,
                turnoutPct = 0
            )
        }

        syncCanonicalTeacherProfile(updatedProfile)
        attachSectionListeners(updatedProfile.department, cleanSec, updatedProfile.assignedIntakes)
        showToast("Switched to Section $cleanSec")
    }

    fun saveAssignedSectionsAndIntakes(context: Context, sectionsInput: String, intakesInput: String) {
        val parsedSections = parseAssignedList(sectionsInput)
        val parsedIntakes = parseAssignedList(intakesInput)
        val cleanIntakesStr = parsedIntakes.joinToString(", ")
        val currentActive = _uiState.value.profile.activeSection
        val nextActive = when {
            currentActive.isNotBlank() && parsedSections.any { it.equals(currentActive, true) } -> currentActive
            parsedSections.isNotEmpty() -> parsedSections.first()
            else -> ""
        }

        val session = SessionManager(context)
        session.setAssignedSections(parsedSections.joinToString(", "))
        session.setAssignedSection(nextActive)
        session.setAssignedIntakes(cleanIntakesStr)
        session.setUserIntake(parsedIntakes.firstOrNull().orEmpty())

        val updatedProfile = _uiState.value.profile.copy(
            assignedSections = parsedSections,
            activeSection = nextActive,
            assignedIntakes = cleanIntakesStr
        )
        _uiState.update { it.copy(profile = updatedProfile) }

        syncCanonicalTeacherProfile(updatedProfile)
        attachSectionListeners(updatedProfile.department, nextActive, cleanIntakesStr)
        showToast("Sections & intakes saved")
    }

    fun releaseActiveSection(context: Context) {
        val secToRelease = _uiState.value.profile.activeSection
        if (secToRelease.isBlank()) return

        val remaining = _uiState.value.profile.assignedSections.filterNot { it.equals(secToRelease, true) }
        val nextActive = remaining.firstOrNull().orEmpty()
        val nextIntakes = if (remaining.isEmpty()) "" else _uiState.value.profile.assignedIntakes

        val session = SessionManager(context)
        session.setAssignedSections(remaining.joinToString(", "))
        session.setAssignedSection(nextActive)
        if (remaining.isEmpty()) {
            session.setAssignedIntakes("")
            session.setUserIntake("")
        }

        val deptKey = sanitizeTeacherDepartment(_uiState.value.profile.department)
        val secKey = sanitizeTeacherSection(secToRelease)
        if (secKey.isNotBlank()) {
            val gateRelease = mapOf<String, Any>(
                "managedByTeacherId" to "",
                "managedByTeacherName" to "",
                "isReleased" to true,
                "releasedAt" to System.currentTimeMillis()
            )
            dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(gateRelease)
            logAdminAction("Released Section $secToRelease", secToRelease)
        }

        val updatedProfile = _uiState.value.profile.copy(
            assignedSections = remaining,
            activeSection = nextActive,
            assignedIntakes = nextIntakes
        )
        _uiState.update { it.copy(profile = updatedProfile) }
        syncCanonicalTeacherProfile(updatedProfile)
        attachSectionListeners(updatedProfile.department, nextActive, nextIntakes)
        showToast("Section $secToRelease released")
    }

    // ══════════════════════════════════════════════════════════════
    // LIVE SECTION LISTENERS
    // ══════════════════════════════════════════════════════════════
    private fun detachSectionListeners() {
        gateControlListener?.let { gateControlRef?.removeEventListener(it) }
        gateControlListener = null
        candidatesListener?.let { candidatesRef?.removeEventListener(it) }
        candidatesListener = null
        votersListener?.let { votersRef?.removeEventListener(it) }
        votersListener = null
        noticesListener?.let { noticesRef?.removeEventListener(it) }
        noticesListener = null
        routineListener?.let { routineRef?.removeEventListener(it) }
        routineListener = null
        auditLogsListener?.let { auditLogsRef?.removeEventListener(it) }
        auditLogsListener = null
    }

    private fun attachSectionListeners(rawDept: String, rawSec: String, rawIntakes: String) {
        detachSectionListeners()
        val deptKey = sanitizeTeacherDepartment(rawDept)
        val secKey = sanitizeTeacherSection(rawSec)
        if (secKey.isBlank()) {
            _uiState.update {
                it.copy(
                    isGateOpen = false,
                    isPaused = false,
                    timerText = "00:00",
                    timerStatus = "No Section",
                    candidates = emptyList(),
                    students = emptyList(),
                    notices = emptyList(),
                    sectionRoutine = emptyList(),
                    auditLogs = emptyList()
                )
            }
            return
        }

        val ctrlBase = dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)

        // 1. Gate & Timer Listener
        gateControlRef = ctrlBase
        gateControlListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isOpen = snapshot.child("isGateOpen").getValue(Boolean::class.java)
                    ?: snapshot.child("isOpen").getValue(Boolean::class.java)
                    ?: false
                val isPaused = snapshot.child("isPaused").getValue(Boolean::class.java) ?: false
                val expiry = snapshot.child("endTimeMillis").getValue(Long::class.java)
                    ?: snapshot.child("expiryTime").getValue(Long::class.java)
                    ?: 0L
                val remaining = snapshot.child("remainingTimeMs").getValue(Long::class.java) ?: 0L
                _uiState.update {
                    it.copy(
                        isGateOpen = isOpen,
                        isPaused = isPaused,
                        expiryTimeMs = expiry,
                        remainingTimeMs = remaining
                    )
                }
                refreshTimerTick()
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        gateControlRef?.addValueEventListener(gateControlListener as ValueEventListener)

        // 2. Candidates Listener
        candidatesRef = ctrlBase?.child("candidates")
        candidatesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists() && snapshot.hasChildren()) {
                    applyCandidatesSnapshot(snapshot, secKey)
                } else {
                    dbRef?.child("candidates")?.addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(rootSnap: DataSnapshot) {
                            applyCandidatesSnapshot(rootSnap, secKey)
                        }
                        override fun onCancelled(error: DatabaseError) {}
                    })
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        candidatesRef?.addValueEventListener(candidatesListener as ValueEventListener)

        // 3. Voters Listener
        votersRef = ctrlBase?.child("voters")
        votersListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val votedKeys = mutableSetOf<String>()
                var count = 0
                for (child in snapshot.children) {
                    count++
                    child.key?.let { votedKeys.add(it) }
                    child.child("studentId").getValue(String::class.java)?.let { votedKeys.add(it) }
                    child.child("id").getValue(String::class.java)?.let { votedKeys.add(it) }
                    child.child("email").getValue(String::class.java)?.let {
                        votedKeys.add(it.replace(".", "_").replace("@", "_"))
                    }
                }
                currentVotedKeySet = votedKeys
                _uiState.update { state ->
                    val updatedStudents = state.students.map { st ->
                        val cleanEmail = st.email.replace(".", "_").replace("@", "_")
                        val cleanId = st.studentId.replace(Regex("[^a-zA-Z0-9_]"), "_")
                        val voted = votedKeys.contains(st.uidKey) ||
                            votedKeys.contains(st.studentId) ||
                            votedKeys.contains(cleanId) ||
                            (cleanEmail.isNotBlank() && votedKeys.contains(cleanEmail))
                        st.copy(hasVoted = voted)
                    }
                    val pct = computeElectionTurnoutPct(count, state.totalVotes, updatedStudents.size)
                    state.copy(
                        voterCount = count,
                        turnoutPct = pct,
                        students = updatedStudents
                    )
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        votersRef?.addValueEventListener(votersListener as ValueEventListener)

        // 4. Section Announcements / Notices Listener
        noticesRef = ctrlBase?.child("announcements")
        noticesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<TeacherNoticeItem>()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val title = child.child("title").getValue(String::class.java).orEmpty()
                    val body = child.child("body").getValue(String::class.java).orEmpty()
                    if (title.isBlank() && body.isBlank()) continue
                    val type = child.child("category").getValue(String::class.java)
                        ?: child.child("type").getValue(String::class.java)
                        ?: NoticeCategory.GENERAL.typeKey
                    val sender = child.child("postedBy").getValue(String::class.java)
                        ?: child.child("sender").getValue(String::class.java)
                        ?: "Teacher"
                    val ts = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    val pinned = child.child("isPinned").getValue(Boolean::class.java) ?: false
                    list.add(
                        TeacherNoticeItem(
                            id = id,
                            title = title,
                            body = body,
                            category = type,
                            sender = sender,
                            section = secKey,
                            timestamp = ts,
                            isPinned = pinned
                        )
                    )
                }
                list.sortWith(compareByDescending<TeacherNoticeItem> { it.isPinned }.thenByDescending { it.timestamp })
                _uiState.update { it.copy(notices = list) }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        noticesRef?.addValueEventListener(noticesListener as ValueEventListener)

        // 5. Section Schedule / Routine Listener
        routineRef = dbRef?.child("sections")?.child(deptKey)?.child(secKey)?.child("schedule")
        routineListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists() && snapshot.hasChildren()) {
                    _uiState.update { it.copy(sectionRoutine = parseSectionRoutineSnapshot(snapshot)) }
                } else {
                    val primaryIntake = parseAssignedList(rawIntakes).firstOrNull().orEmpty()
                    if (primaryIntake.isNotBlank()) {
                        dbRef?.child("routines")?.child(deptKey)?.child(primaryIntake)?.child(secKey)?.child("schedule")
                            ?.addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(rSnap: DataSnapshot) {
                                    _uiState.update { it.copy(sectionRoutine = parseSectionRoutineSnapshot(rSnap)) }
                                }
                                override fun onCancelled(error: DatabaseError) {}
                            })
                    } else {
                        _uiState.update { it.copy(sectionRoutine = emptyList()) }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        routineRef?.addValueEventListener(routineListener as ValueEventListener)

        // 6. Admin Audit Logs Listener (latest 40)
        auditLogsRef = ctrlBase?.child("admin_logs")?.limitToLast(40)
        auditLogsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val logs = mutableListOf<TeacherAuditLogItem>()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val action = child.child("action").getValue(String::class.java).orEmpty()
                    if (action.isBlank()) continue
                    val admin = child.child("adminName").getValue(String::class.java) ?: "Teacher"
                    val ts = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    logs.add(TeacherAuditLogItem(id = id, action = action, adminName = admin, section = secKey, timestamp = ts))
                }
                logs.sortByDescending { it.timestamp }
                _uiState.update { it.copy(auditLogs = logs) }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        auditLogsRef?.addValueEventListener(auditLogsListener as ValueEventListener)

        refreshSectionStudents()
    }

    private fun parseSectionRoutineSnapshot(snapshot: DataSnapshot): List<TeacherRoutineClassItem> {
        val items = mutableListOf<TeacherRoutineClassItem>()
        for (child in snapshot.children) {
            val id = child.key ?: continue
            val day = normalizeDayCode(child.child("day").getValue(String::class.java).orEmpty())
            val course = (child.child("course").getValue(String::class.java)
                ?: child.child("courseCode").getValue(String::class.java)
                ?: child.child("subject").getValue(String::class.java)).orEmpty()
            if (day.isBlank() || course.isBlank()) continue
            val faculty = child.child("faculty").getValue(String::class.java)
                ?: child.child("teacher").getValue(String::class.java) ?: "TBA"
            val room = child.child("room").getValue(String::class.java) ?: "TBA"
            var start = child.child("startTime").getValue(String::class.java) ?: "08:15 AM"
            var end = child.child("endTime").getValue(String::class.java) ?: "09:45 AM"
            val slot = child.child("timeSlot").getValue(String::class.java)
            if (!slot.isNullOrBlank() && slot.contains("-")) {
                val parts = slot.split("-")
                if (parts.size == 2) {
                    start = parts[0].trim()
                    end = parts[1].trim()
                }
            }
            val cancelled = child.child("isCancelledToday").getValue(Boolean::class.java) ?: false
            items.add(
                TeacherRoutineClassItem(
                    id = id,
                    day = day,
                    course = course,
                    faculty = faculty,
                    room = room,
                    startTime = start,
                    endTime = end,
                    isCancelledToday = cancelled
                )
            )
        }
        return items
    }

    private fun applyCandidatesSnapshot(snapshot: DataSnapshot, activeSecKey: String) {
        val list = mutableListOf<TeacherCandidateItem>()
        var votesSum = 0
        var idx = 0
        for (ds in snapshot.children) {
            val cid = ds.key ?: continue
            val candSec = sanitizeTeacherSection(
                ds.child("section").getValue(String::class.java)
                    ?: ds.child("assignedSection").getValue(String::class.java)
            )
            if (candSec.isNotBlank() && !candSec.equals(activeSecKey, ignoreCase = true)) continue
            val name = ds.child("name").getValue(String::class.java)?.takeIf { it.isNotBlank() } ?: continue
            val votes = parseSafeVotes(ds.child("votes").value)
            val manifesto = ds.child("manifesto").getValue(String::class.java).orEmpty()
            val imageUrl = ds.child("imageUrl").getValue(String::class.java).orEmpty()
            val dept = ds.child("dept").getValue(String::class.java).orEmpty()
            votesSum += votes
            list.add(
                TeacherCandidateItem(
                    id = cid,
                    name = name,
                    votes = votes,
                    manifesto = manifesto,
                    imageUrl = imageUrl,
                    section = activeSecKey,
                    dept = dept,
                    colorHex = candidateColorForIndex(idx++)
                )
            )
        }
        list.sortByDescending { it.votes }
        _uiState.update { state ->
            val pct = computeElectionTurnoutPct(state.voterCount, votesSum, state.students.size)
            state.copy(
                candidates = list,
                totalVotes = votesSum,
                turnoutPct = pct
            )
        }
    }

    private fun parseSafeVotes(raw: Any?): Int {
        return when (raw) {
            is Long -> raw.toInt()
            is Int -> raw
            is String -> raw.toIntOrNull() ?: 0
            else -> 0
        }.coerceAtLeast(0)
    }

    private fun startTimerLoop() {
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        timerRunnable = object : Runnable {
            override fun run() {
                refreshTimerTick()
                timerHandler.postDelayed(this, 1000L)
            }
        }
        timerHandler.post(timerRunnable!!)
    }

    private fun refreshTimerTick() {
        val state = _uiState.value
        if (!state.isGateOpen) {
            if (state.timerText != "00:00" || state.timerStatus != "Closed") {
                _uiState.update { it.copy(timerText = "00:00", timerStatus = "Closed") }
            }
            return
        }
        if (state.isPaused) {
            val formatted = formatCountdownMmSs(state.remainingTimeMs)
            _uiState.update { it.copy(timerText = formatted, timerStatus = "Paused") }
            return
        }
        val diff = state.expiryTimeMs - System.currentTimeMillis()
        if (diff <= 0L) {
            _uiState.update { it.copy(timerText = "00:00", timerStatus = "Time Up") }
        } else {
            _uiState.update { it.copy(timerText = formatCountdownMmSs(diff), timerStatus = "Live") }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // ELECTION CONTROLS & PDF EXPORT
    // ══════════════════════════════════════════════════════════════
    fun setVotingGateOpen(open: Boolean) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) {
            showToast("Please assign a section first")
            return
        }

        val now = System.currentTimeMillis()
        val currentExpiry = _uiState.value.expiryTimeMs
        val nextExpiry = if (open) {
            if (currentExpiry > now) currentExpiry else now + 15 * 60 * 1000L
        } else {
            now
        }

        val updates = mapOf<String, Any>(
            "isGateOpen" to open,
            "isOpen" to open,
            "isPaused" to false,
            "status" to if (open) "Open" else "Closed",
            "expiryTime" to nextExpiry,
            "endTimeMillis" to nextExpiry,
            "remainingTimeMs" to 0L
        )
        dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(updates)
        dbRef?.child("sections")?.child(deptKey)?.child(secKey)?.child("master_voting_enabled")?.setValue(open)

        logAdminAction(if (open) "Opened Live Voting for Section $secKey" else "Locked Live Voting for Section $secKey")
        broadcastNoticeInternal(
            title = if (open) "Live Voting is OPEN (Sec $secKey)" else "Live Voting is LOCKED (Sec $secKey)",
            body = if (open) "${profile.name} opened CR voting for Section $secKey. Cast your vote now!"
            else "Live CR voting for Section $secKey has been locked by ${profile.name}.",
            category = "GATE_CONTROL"
        )
    }

    fun adjustElectionTimer(deltaMs: Long) {
        val state = _uiState.value
        if (!state.isGateOpen) {
            showToast("Open the voting gate first")
            return
        }
        val deptKey = sanitizeTeacherDepartment(state.profile.department)
        val secKey = sanitizeTeacherSection(state.profile.activeSection)
        if (secKey.isBlank()) return

        val now = System.currentTimeMillis()
        val updates = mutableMapOf<String, Any>()
        if (state.isPaused) {
            val nextRem = (state.remainingTimeMs + deltaMs).coerceAtLeast(0L)
            updates["remainingTimeMs"] = nextRem
        } else {
            val base = maxOf(now, state.expiryTimeMs)
            val nextExp = (base + deltaMs).coerceAtLeast(now)
            updates["expiryTime"] = nextExp
            updates["endTimeMillis"] = nextExp
        }

        dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(updates)?.addOnSuccessListener {
            val mins = (deltaMs / 60_000L).toInt()
            val label = if (mins >= 0) "+$mins min" else "$mins min"
            logAdminAction("Adjusted election timer ($label) for Section $secKey")
            if (mins > 0) {
                broadcastNoticeInternal(
                    title = "Voting Time Extended (Sec $secKey)",
                    body = "${state.profile.name} added +$mins minutes to live voting.",
                    category = "TIMER_EXTEND"
                )
            }
        }
    }

    fun togglePauseResumeVoting() {
        val state = _uiState.value
        if (!state.isGateOpen) return
        val deptKey = sanitizeTeacherDepartment(state.profile.department)
        val secKey = sanitizeTeacherSection(state.profile.activeSection)
        if (secKey.isBlank()) return

        val now = System.currentTimeMillis()
        if (state.isPaused) {
            val nextExpiry = now + state.remainingTimeMs
            val updates = mapOf<String, Any>(
                "isPaused" to false,
                "status" to "Open",
                "expiryTime" to nextExpiry,
                "endTimeMillis" to nextExpiry,
                "remainingTimeMs" to 0L
            )
            dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(updates)?.addOnSuccessListener {
                logAdminAction("Resumed Live Voting for Section $secKey")
                broadcastNoticeInternal("Voting Resumed (Sec $secKey)", "Live CR voting has resumed!", "TIMER_RESUME")
            }
        } else {
            val remaining = (state.expiryTimeMs - now).coerceAtLeast(0L)
            val updates = mapOf<String, Any>(
                "isPaused" to true,
                "status" to "Paused",
                "remainingTimeMs" to remaining,
                "endTimeMillis" to now
            )
            dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(updates)?.addOnSuccessListener {
                logAdminAction("Paused Live Voting for Section $secKey")
                broadcastNoticeInternal("Voting Paused (Sec $secKey)", "Live CR voting is temporarily paused.", "TIMER_PAUSE")
            }
        }
    }

    fun endVotingNow() {
        val state = _uiState.value
        val deptKey = sanitizeTeacherDepartment(state.profile.department)
        val secKey = sanitizeTeacherSection(state.profile.activeSection)
        if (secKey.isBlank()) return
        val now = System.currentTimeMillis()
        val updates = mapOf<String, Any>(
            "isOpen" to false,
            "isGateOpen" to false,
            "isPaused" to false,
            "status" to "Closed",
            "expiryTime" to now,
            "endTimeMillis" to now,
            "remainingTimeMs" to 0L
        )
        dbRef?.child("voting_controls")?.child(deptKey)?.child(secKey)?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Voting concluded")
            logAdminAction("Ended Live Voting for Section $secKey")
            broadcastNoticeInternal(
                title = "Voting Concluded (Sec $secKey)",
                body = "Live CR voting for Section $secKey has concluded!",
                category = "TIMER_END"
            )
        }
    }

    fun addCandidate(rawName: String, rawManifesto: String) {
        val name = rawName.trim()
        if (name.isBlank()) {
            showToast("Candidate name is required")
            return
        }
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) {
            showToast("Assign an active section first")
            return
        }
        val cid = dbRef?.child("candidates")?.push()?.key ?: return
        val manifesto = rawManifesto.trim().ifBlank {
            "Committed to student welfare, transparent CR communication, and academic support."
        }
        val payload = mapOf<String, Any>(
            "name" to name,
            "votes" to 0,
            "imageUrl" to "",
            "dept" to profile.department,
            "section" to secKey,
            "assignedSection" to secKey,
            "manifesto" to manifesto
        )
        val childUpdates = mapOf<String, Any>(
            "candidates/$cid" to payload,
            "voting_controls/$deptKey/$secKey/candidates/$cid" to payload,
            "voting_controls/$deptKey/$secKey/votes/$cid" to 0,
            "sections/$deptKey/$secKey/candidates/$cid" to payload
        )
        dbRef?.updateChildren(childUpdates)?.addOnSuccessListener {
            showToast("$name added as candidate")
            logAdminAction("Added candidate $name in Section $secKey")
            broadcastNoticeInternal(
                title = "New Candidate Added (Sec $secKey)",
                body = "$name is now contesting in Section $secKey CR Election.",
                category = "NEW_CANDIDATE"
            )
        }
    }

    fun updateCandidate(candidateId: String, newName: String, newManifesto: String) {
        val cleanName = newName.trim()
        if (candidateId.isBlank() || cleanName.isBlank()) return
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        val manifesto = newManifesto.trim()

        val updates = mutableMapOf<String, Any>(
            "candidates/$candidateId/name" to cleanName,
            "candidates/$candidateId/manifesto" to manifesto
        )
        if (secKey.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/candidates/$candidateId/name"] = cleanName
            updates["voting_controls/$deptKey/$secKey/candidates/$candidateId/manifesto"] = manifesto
            updates["sections/$deptKey/$secKey/candidates/$candidateId/name"] = cleanName
            updates["sections/$deptKey/$secKey/candidates/$candidateId/manifesto"] = manifesto
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Candidate updated")
            logAdminAction("Updated candidate $cleanName in Section $secKey")
        }
    }

    fun deleteCandidate(candidate: TeacherCandidateItem) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        val updates = mutableMapOf<String, Any?>(
            "candidates/${candidate.id}" to null
        )
        if (secKey.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/candidates/${candidate.id}"] = null
            updates["voting_controls/$deptKey/$secKey/votes/${candidate.id}"] = null
            updates["sections/$deptKey/$secKey/candidates/${candidate.id}"] = null
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Removed ${candidate.name}")
            logAdminAction("Removed candidate ${candidate.name} from Section $secKey")
        }
    }

    fun debugAddTestVote(candidate: TeacherCandidateItem) {
        if (!BuildConfig.DEBUG) return
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) return
        val nextVotes = candidate.votes + 1
        val updates = mapOf<String, Any>(
            "candidates/${candidate.id}/votes" to nextVotes,
            "voting_controls/$deptKey/$secKey/candidates/${candidate.id}/votes" to nextVotes,
            "voting_controls/$deptKey/$secKey/votes/${candidate.id}" to nextVotes,
            "sections/$deptKey/$secKey/candidates/${candidate.id}/votes" to nextVotes
        )
        dbRef?.updateChildren(updates)
    }

    fun startRunOffElection(keepOnlyTiedLeaders: Boolean = true) {
        val state = _uiState.value
        val deptKey = sanitizeTeacherDepartment(state.profile.department)
        val secKey = sanitizeTeacherSection(state.profile.activeSection)
        if (secKey.isBlank()) return

        val tied = detectElectionTieCandidates(state.candidates)
        val keepIds = if (keepOnlyTiedLeaders && tied.size >= 2) tied.map { it.id }.toSet() else state.candidates.map { it.id }.toSet()

        val updates = mutableMapOf<String, Any?>(
            "voting_controls/$deptKey/$secKey/voters" to null,
            "sections/$deptKey/$secKey/voters" to null
        )
        for (cand in state.candidates) {
            if (keepIds.contains(cand.id)) {
                updates["candidates/${cand.id}/votes"] = 0
                updates["voting_controls/$deptKey/$secKey/candidates/${cand.id}/votes"] = 0
                updates["voting_controls/$deptKey/$secKey/votes/${cand.id}"] = 0
                updates["sections/$deptKey/$secKey/candidates/${cand.id}/votes"] = 0
            } else {
                updates["candidates/${cand.id}"] = null
                updates["voting_controls/$deptKey/$secKey/candidates/${cand.id}"] = null
                updates["voting_controls/$deptKey/$secKey/votes/${cand.id}"] = null
                updates["sections/$deptKey/$secKey/candidates/${cand.id}"] = null
            }
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Run-off ready! Votes reset to 0.")
            logAdminAction("Started Run-Off Round in Section $secKey")
            broadcastNoticeInternal(
                title = "Run-Off Election Started (Sec $secKey)",
                body = "A tie-breaker run-off round is ready for Section $secKey. Please cast your vote again!",
                category = "RUN_OFF"
            )
        }
    }

    fun resetAllElectionData() {
        val state = _uiState.value
        val deptKey = sanitizeTeacherDepartment(state.profile.department)
        val secKey = sanitizeTeacherSection(state.profile.activeSection)
        if (secKey.isBlank()) return

        val updates = mutableMapOf<String, Any?>(
            "voting_controls/$deptKey/$secKey/candidates" to null,
            "voting_controls/$deptKey/$secKey/votes" to null,
            "voting_controls/$deptKey/$secKey/voters" to null,
            "voting_controls/$deptKey/$secKey/isGateOpen" to false,
            "voting_controls/$deptKey/$secKey/isOpen" to false,
            "voting_controls/$deptKey/$secKey/isPaused" to false,
            "voting_controls/$deptKey/$secKey/status" to "Closed",
            "sections/$deptKey/$secKey/candidates" to null,
            "sections/$deptKey/$secKey/voters" to null
        )
        state.candidates.forEach { cand ->
            updates["candidates/${cand.id}"] = null
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Election portal reset")
            logAdminAction("Reset all election candidates & votes for Section $secKey")
            broadcastNoticeInternal(
                title = "Election Portal Reset (Sec $secKey)",
                body = "Election data for Section $secKey has been reset by ${state.profile.name}.",
                category = "RESET"
            )
        }
    }

    fun promoteCandidateToCr(candidate: TeacherCandidateItem) {
        val matched = _uiState.value.students.firstOrNull {
            it.name.equals(candidate.name, ignoreCase = true)
        }
        if (matched != null) {
            if (matched.isCr) {
                showToast("${matched.name} is already CR")
            } else {
                toggleStudentCrStatus(matched)
            }
        } else {
            val secKey = sanitizeTeacherSection(_uiState.value.profile.activeSection)
            broadcastNoticeInternal(
                title = "Official CR Elected (Sec $secKey)",
                body = "Congratulations! ${candidate.name} has been declared Class Representative of Section $secKey.",
                category = "CR_ELECTED"
            )
            logAdminAction("Declared ${candidate.name} as elected CR for Section $secKey")
            showToast("${candidate.name} announced as CR! (Link role from Students tab once enrolled)")
        }
    }

    fun exportOfficialElectionPdf(activity: FragmentActivity) {
        val state = _uiState.value
        if (state.isGeneratingPdf) return
        if (activity.supportFragmentManager.findFragmentByTag(PdfReadyBottomSheet.TAG) != null) return
        if (state.profile.activeSection.isBlank()) {
            showToast("Select a section before exporting PDF")
            return
        }

        _uiState.update { it.copy(isGeneratingPdf = true) }
        val results = state.candidates.sortedByDescending { it.votes }.mapIndexed { idx, c ->
            PdfReportGenerator.CandidateResult(
                c.name,
                state.profile.department,
                c.votes,
                idx + 1
            )
        }
        val effectiveVotes = maxOf(state.totalVotes, state.voterCount)
        val totalEligible = maxOf(state.students.size, effectiveVotes, 1)
        val turnoutLabel = "${computeElectionTurnoutPct(state.voterCount, state.totalVotes, state.students.size)}%"

        viewModelScope.launch {
            val pdfFile = withContext(Dispatchers.IO) {
                try {
                    PdfReportGenerator.generatePdfDocument(
                        activity,
                        state.profile.name,
                        state.profile.department,
                        state.profile.activeSection,
                        effectiveVotes,
                        totalEligible,
                        turnoutLabel,
                        state.isGateOpen,
                        ArrayList(results)
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "PDF generation failed", e)
                    null
                }
            }
            _uiState.update { it.copy(isGeneratingPdf = false) }
            if (pdfFile != null && pdfFile.exists() && !activity.isFinishing && !activity.isDestroyed) {
                if (activity.supportFragmentManager.findFragmentByTag(PdfReadyBottomSheet.TAG) == null) {
                    PdfReadyBottomSheet.newInstance(pdfFile)
                        .showAllowingStateLoss(activity.supportFragmentManager, PdfReadyBottomSheet.TAG)
                }
                logAdminAction("Exported Official Election Result PDF for Section ${state.profile.activeSection}")
            } else {
                showToast("Failed to generate PDF report")
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // STUDENT DIRECTORY & CR MANAGEMENT
    // ══════════════════════════════════════════════════════════════
    fun refreshSectionStudents() {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        val intakes = profile.assignedIntakes.trim()

        if (secKey.isBlank() || intakes.isBlank() || intakes == "--") {
            _uiState.update { it.copy(students = emptyList(), isLoadingStudents = false) }
            return
        }

        _uiState.update { it.copy(isLoadingStudents = true) }
        val merged = linkedMapOf<String, TeacherStudentItem>()
        var rtdbDone = false
        var fsDone = false

        fun finishIfBothReady() {
            if (!rtdbDone || !fsDone) return
            val sorted = merged.values.sortedBy { it.studentId.lowercase(Locale.ROOT) }
            _uiState.update { state ->
                val pct = computeElectionTurnoutPct(state.voterCount, state.totalVotes, sorted.size)
                state.copy(
                    students = sorted,
                    isLoadingStudents = false,
                    turnoutPct = pct
                )
            }
        }

        fun ingestRecord(
            docOrKey: String,
            rawId: String?,
            name: String?,
            email: String?,
            rawIntake: String?,
            rawSec: String?,
            rawDept: String?,
            role: String?,
            photo: String?,
            isCrFlag: Boolean?,
            fromRtdb: Boolean
        ) {
            if (!role.isNullOrBlank() && (role.contains("teacher", true) || role.contains("admin", true))) return
            val cleanStudentSec = sanitizeTeacherSection(rawSec)
            if (!cleanStudentSec.equals(secKey, ignoreCase = true)) return
            if (!isStudentMatchingTeacherIntake(intakes, rawIntake)) return
            val cleanStudentDept = sanitizeTeacherDepartment(rawDept)
            if (!rawDept.isNullOrBlank() && rawDept != "--" && !cleanStudentDept.equals(deptKey, true)) return

            val displayId = rawId?.takeIf { it.isNotBlank() && it != "--" && !it.contains("@") } ?: docOrKey
            val displayName = name?.takeIf { it.isNotBlank() } ?: "Student"
            val cleanEmail = email.orEmpty().trim()
            val dedupeKey = displayId.lowercase(Locale.ROOT)
            val isCr = (isCrFlag == true) || (role?.contains("CR", ignoreCase = true) == true)

            val sanitizedEmail = cleanEmail.replace(".", "_").replace("@", "_")
            val sanitizedId = displayId.replace(Regex("[^a-zA-Z0-9_]"), "_")
            val hasVoted = currentVotedKeySet.contains(docOrKey) ||
                currentVotedKeySet.contains(displayId) ||
                currentVotedKeySet.contains(sanitizedId) ||
                (sanitizedEmail.isNotBlank() && currentVotedKeySet.contains(sanitizedEmail))

            val existing = merged[dedupeKey]
            merged[dedupeKey] = TeacherStudentItem(
                uidKey = if (fromRtdb) docOrKey else (existing?.uidKey ?: docOrKey),
                firestoreId = if (!fromRtdb) docOrKey else (existing?.firestoreId.orEmpty()),
                studentId = displayId,
                name = displayName,
                email = cleanEmail.ifBlank { existing?.email.orEmpty() },
                intake = rawIntake?.trim().orEmpty(),
                section = cleanStudentSec,
                department = rawDept?.trim().takeUnless { it.isNullOrBlank() } ?: profile.department,
                profileImageUrl = photo?.takeIf { it.isNotBlank() } ?: existing?.profileImageUrl.orEmpty(),
                isCr = isCr || (existing?.isCr == true),
                hasVoted = hasVoted || (existing?.hasVoted == true),
                initials = computeInitials(displayName)
            )
        }

        dbRef?.child("users")?.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (u in snapshot.children) {
                    val key = u.key ?: continue
                    ingestRecord(
                        docOrKey = key,
                        rawId = u.child("id").getValue(String::class.java) ?: u.child("studentId").getValue(String::class.java),
                        name = u.child("name").getValue(String::class.java),
                        email = u.child("email").getValue(String::class.java),
                        rawIntake = u.child("intake").getValue(String::class.java),
                        rawSec = u.child("section").getValue(String::class.java) ?: u.child("assignedSection").getValue(String::class.java),
                        rawDept = u.child("dept").getValue(String::class.java) ?: u.child("department").getValue(String::class.java),
                        role = u.child("role").getValue(String::class.java),
                        photo = u.child("profileImageUrl").getValue(String::class.java),
                        isCrFlag = u.child("isCr").getValue(Boolean::class.java),
                        fromRtdb = true
                    )
                }
                rtdbDone = true
                finishIfBothReady()
            }

            override fun onCancelled(error: DatabaseError) {
                rtdbDone = true
                finishIfBothReady()
            }
        })

        FirebaseFirestore.getInstance().collection("users").get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null) {
                    for (doc in task.result!!) {
                        ingestRecord(
                            docOrKey = doc.id,
                            rawId = doc.getString("id") ?: doc.getString("studentId"),
                            name = doc.getString("name"),
                            email = doc.getString("email"),
                            rawIntake = doc.getString("intake"),
                            rawSec = doc.getString("section") ?: doc.getString("assignedSection"),
                            rawDept = doc.getString("dept") ?: doc.getString("department"),
                            role = doc.getString("role"),
                            photo = doc.getString("profileImageUrl"),
                            isCrFlag = doc.getBoolean("isCr"),
                            fromRtdb = false
                        )
                    }
                }
                fsDone = true
                finishIfBothReady()
            }
    }

    fun toggleStudentCrStatus(student: TeacherStudentItem) {
        val nextCr = !student.isCr
        val nextRole = if (nextCr) "CR" else "Student"
        val deptKey = sanitizeTeacherDepartment(student.department.ifBlank { _uiState.value.profile.department })
        val secKey = sanitizeTeacherSection(student.section.ifBlank { _uiState.value.profile.activeSection })

        dbRef?.child("users")?.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val updates = mutableMapOf<String, Any>()
                for (ds in snapshot.children) {
                    val key = ds.key ?: continue
                    val id = ds.child("id").getValue(String::class.java)
                    val email = ds.child("email").getValue(String::class.java)
                    if (key.equals(student.uidKey, true) ||
                        key.equals(student.studentId, true) ||
                        (id != null && id.equals(student.studentId, true)) ||
                        (!email.isNullOrBlank() && email.equals(student.email, true))
                    ) {
                        updates["users/$key/isCr"] = nextCr
                        updates["users/$key/role"] = nextRole
                        updates["sections/$deptKey/$secKey/students/$key/isCr"] = nextCr
                        updates["sections/$deptKey/$secKey/students/$key/role"] = nextRole
                    }
                }
                if (student.uidKey.isNotBlank()) {
                    updates["users/${student.uidKey}/isCr"] = nextCr
                    updates["users/${student.uidKey}/role"] = nextRole
                }

                dbRef?.updateChildren(updates)?.addOnSuccessListener {
                    val fs = FirebaseFirestore.getInstance()
                    if (student.firestoreId.isNotBlank()) {
                        fs.collection("users").document(student.firestoreId)
                            .update(mapOf("isCr" to nextCr, "role" to nextRole))
                    } else if (student.studentId.isNotBlank()) {
                        fs.collection("users").whereEqualTo("id", student.studentId).get()
                            .addOnSuccessListener { q ->
                                q?.documents?.forEach { d -> d.reference.update("isCr", nextCr, "role", nextRole) }
                            }
                    }

                    _uiState.update { state ->
                        state.copy(
                            students = state.students.map {
                                if (it.studentId.equals(student.studentId, true)) it.copy(isCr = nextCr) else it
                            }
                        )
                    }

                    val verb = if (nextCr) "Promoted ${student.name} to CR" else "Revoked CR role from ${student.name}"
                    showToast(verb)
                    logAdminAction("$verb in Section $secKey")
                    if (nextCr) {
                        broadcastNoticeInternal(
                            title = "New Class Representative (Sec $secKey)",
                            body = "${student.name} (ID: ${student.studentId}) is now an official CR of Section $secKey.",
                            category = "CR_ASSIGNED"
                        )
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                showToast("Failed to update CR status")
            }
        })
    }

    fun resetSingleStudentVote(student: TeacherStudentItem) {
        val deptKey = sanitizeTeacherDepartment(student.department.ifBlank { _uiState.value.profile.department })
        val secKey = sanitizeTeacherSection(student.section.ifBlank { _uiState.value.profile.activeSection })
        if (secKey.isBlank()) return

        val updates = mutableMapOf<String, Any?>()
        if (student.studentId.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/voters/${student.studentId}"] = null
            val cleanId = student.studentId.replace(Regex("[^a-zA-Z0-9_]"), "_")
            updates["voting_controls/$deptKey/$secKey/voters/$cleanId"] = null
        }
        if (student.uidKey.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/voters/${student.uidKey}"] = null
        }
        if (student.email.isNotBlank()) {
            val cleanEmail = student.email.replace(".", "_").replace("@", "_")
            updates["voting_controls/$deptKey/$secKey/voters/$cleanEmail"] = null
        }

        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            _uiState.update { state ->
                state.copy(
                    students = state.students.map {
                        if (it.studentId.equals(student.studentId, true)) it.copy(hasVoted = false) else it
                    }
                )
            }
            showToast("Vote reset for ${student.name}")
            logAdminAction("Reset vote for ${student.name} (${student.studentId}) in Section $secKey")
        }
    }

    fun removeStudentFromSection(student: TeacherStudentItem) {
        val deptKey = sanitizeTeacherDepartment(student.department.ifBlank { _uiState.value.profile.department })
        val secKey = sanitizeTeacherSection(student.section.ifBlank { _uiState.value.profile.activeSection })

        dbRef?.child("users")?.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val updates = mutableMapOf<String, Any?>()
                for (ds in snapshot.children) {
                    val key = ds.key ?: continue
                    val id = ds.child("id").getValue(String::class.java)
                    val email = ds.child("email").getValue(String::class.java)
                    if (key.equals(student.uidKey, true) ||
                        (id != null && id.equals(student.studentId, true)) ||
                        (!email.isNullOrBlank() && email.equals(student.email, true))
                    ) {
                        updates["users/$key/section"] = ""
                        updates["users/$key/assignedSection"] = ""
                        updates["sections/$deptKey/$secKey/students/$key"] = null
                    }
                }
                dbRef?.updateChildren(updates)?.addOnSuccessListener {
                    if (student.firestoreId.isNotBlank()) {
                        FirebaseFirestore.getInstance().collection("users").document(student.firestoreId)
                            .update(mapOf("section" to "", "assignedSection" to ""))
                    }
                    _uiState.update { state ->
                        state.copy(students = state.students.filterNot { it.studentId.equals(student.studentId, true) })
                    }
                    showToast("Removed ${student.name} from Section $secKey")
                    logAdminAction("Removed ${student.name} (${student.studentId}) from Section $secKey")
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ══════════════════════════════════════════════════════════════
    // CLASSROOM HUB: NOTICES & LIVE SECTION ROUTINE SYNC
    // ══════════════════════════════════════════════════════════════
    fun postSectionNotice(
        rawTitle: String,
        rawBody: String,
        category: NoticeCategory,
        isPinned: Boolean
    ) {
        val title = rawTitle.trim()
        val body = rawBody.trim()
        if (title.isBlank() || body.isBlank()) {
            showToast("Enter both notice title and message")
            return
        }
        val secKey = sanitizeTeacherSection(_uiState.value.profile.activeSection)
        if (secKey.isBlank()) {
            showToast("Select or assign a section first")
            return
        }
        broadcastNoticeInternal(title, body, category.typeKey, isPinned)
        logAdminAction("Broadcasted ${category.label} notice '$title' to Section $secKey")
        showToast("Notice sent to Section $secKey")
    }

    fun togglePinNotice(notice: TeacherNoticeItem) {
        val deptKey = sanitizeTeacherDepartment(_uiState.value.profile.department)
        val secKey = sanitizeTeacherSection(_uiState.value.profile.activeSection)
        if (secKey.isBlank()) return
        val nextPinned = !notice.isPinned
        val updates = mapOf<String, Any>(
            "voting_controls/$deptKey/$secKey/announcements/${notice.id}/isPinned" to nextPinned,
            "sections/$deptKey/$secKey/announcements/${notice.id}/isPinned" to nextPinned
        )
        dbRef?.updateChildren(updates)
    }

    fun deleteSectionNotice(notice: TeacherNoticeItem) {
        val deptKey = sanitizeTeacherDepartment(_uiState.value.profile.department)
        val secKey = sanitizeTeacherSection(_uiState.value.profile.activeSection)
        if (secKey.isBlank()) return
        val updates = mapOf<String, Any?>(
            "announcements/${notice.id}" to null,
            "voting_controls/$deptKey/$secKey/announcements/${notice.id}" to null,
            "sections/$deptKey/$secKey/announcements/${notice.id}" to null
        )
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Notice deleted")
        }
    }

    fun saveOrUpdateSectionClass(
        existingId: String?,
        day: String,
        course: String,
        room: String,
        startTime: String,
        endTime: String,
        notifyStudents: Boolean
    ) {
        val cleanCourse = course.trim()
        val cleanRoom = room.trim().ifBlank { "TBA" }
        if (cleanCourse.isBlank()) {
            showToast("Course code / title is required")
            return
        }
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) {
            showToast("Assign a section first")
            return
        }
        val primaryIntake = parseAssignedList(profile.assignedIntakes).firstOrNull().orEmpty()
        val normDay = normalizeDayCode(day)
        val itemId = existingId?.takeIf { it.isNotBlank() }
            ?: "${normDay}_${cleanCourse.replace(Regex("[^a-zA-Z0-9]"), "_")}_${startTime.replace(Regex("[^a-zA-Z0-9]"), "")}"

        val payload = mapOf<String, Any>(
            "day" to normDay,
            "course" to cleanCourse,
            "courseCode" to cleanCourse,
            "faculty" to profile.name,
            "room" to cleanRoom,
            "startTime" to startTime.trim(),
            "endTime" to endTime.trim(),
            "timeSlot" to "${startTime.trim()} - ${endTime.trim()}",
            "section" to secKey,
            "intake" to primaryIntake,
            "isCancelledToday" to false
        )

        val updates = mutableMapOf<String, Any>(
            "sections/$deptKey/$secKey/schedule/$itemId" to payload
        )
        if (primaryIntake.isNotBlank()) {
            updates["routines/$deptKey/$primaryIntake/$secKey/schedule/$itemId"] = payload
        }

        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast(if (existingId == null) "Class published to section routine" else "Class updated")
            logAdminAction("${if (existingId == null) "Added" else "Updated"} class $cleanCourse ($normDay) in Section $secKey")
            if (notifyStudents) {
                broadcastNoticeInternal(
                    title = "Class Update · $cleanCourse",
                    body = "$normDay · ${startTime.trim()} - ${endTime.trim()} · $cleanRoom (Updated by ${profile.name})",
                    category = NoticeCategory.ROOM_CHANGE.typeKey
                )
            }
        }
    }

    fun toggleCancelSectionClassToday(item: TeacherRoutineClassItem) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) return
        val primaryIntake = parseAssignedList(profile.assignedIntakes).firstOrNull().orEmpty()
        val nextCancelled = !item.isCancelledToday

        val updates = mutableMapOf<String, Any>(
            "sections/$deptKey/$secKey/schedule/${item.id}/isCancelledToday" to nextCancelled
        )
        if (primaryIntake.isNotBlank()) {
            updates["routines/$deptKey/$primaryIntake/$secKey/schedule/${item.id}/isCancelledToday"] = nextCancelled
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            val statusMsg = if (nextCancelled) "Marked ${item.course} cancelled" else "Restored ${item.course}"
            showToast(statusMsg)
            logAdminAction("$statusMsg for Section $secKey")
            broadcastNoticeInternal(
                title = if (nextCancelled) "Class Cancelled · ${item.course}" else "Class Restored · ${item.course}",
                body = if (nextCancelled) "${item.course} (${item.startTime} - ${item.endTime}) is cancelled for Section $secKey."
                else "${item.course} (${item.startTime} - ${item.endTime}, ${item.room}) will be held as scheduled.",
                category = NoticeCategory.CLASS_CANCELLED.typeKey
            )
        }
    }

    fun deleteSectionClass(item: TeacherRoutineClassItem) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        if (secKey.isBlank()) return
        val primaryIntake = parseAssignedList(profile.assignedIntakes).firstOrNull().orEmpty()

        val updates = mutableMapOf<String, Any?>(
            "sections/$deptKey/$secKey/schedule/${item.id}" to null
        )
        if (primaryIntake.isNotBlank()) {
            updates["routines/$deptKey/$primaryIntake/$secKey/schedule/${item.id}"] = null
        }
        dbRef?.updateChildren(updates)?.addOnSuccessListener {
            showToast("Removed ${item.course} from schedule")
        }
    }

    private fun broadcastNoticeInternal(
        title: String,
        body: String,
        category: String,
        isPinned: Boolean = false
    ) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(profile.activeSection)
        val notifId = dbRef?.child("announcements")?.push()?.key ?: return

        val payload = mapOf<String, Any>(
            "title" to title,
            "body" to body,
            "type" to category,
            "category" to category,
            "postedBy" to profile.name,
            "sender" to profile.name,
            "section" to secKey,
            "isPinned" to isPinned,
            "timestamp" to ServerValue.TIMESTAMP
        )
        val updates = mutableMapOf<String, Any>(
            "announcements/$notifId" to payload
        )
        if (secKey.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/announcements/$notifId"] = payload
            updates["sections/$deptKey/$secKey/announcements/$notifId"] = payload
        }
        dbRef?.updateChildren(updates)
    }

    private fun logAdminAction(action: String, overrideSection: String? = null) {
        val profile = _uiState.value.profile
        val deptKey = sanitizeTeacherDepartment(profile.department)
        val secKey = sanitizeTeacherSection(overrideSection ?: profile.activeSection)
        val logId = dbRef?.child("admin_logs")?.push()?.key ?: return

        val log = mapOf<String, Any>(
            "adminName" to profile.name,
            "adminEmail" to profile.email,
            "action" to action,
            "section" to secKey,
            "timestamp" to ServerValue.TIMESTAMP
        )
        val updates = mutableMapOf<String, Any>(
            "admin_logs/$logId" to log
        )
        if (secKey.isNotBlank()) {
            updates["voting_controls/$deptKey/$secKey/admin_logs/$logId"] = log
        }
        dbRef?.updateChildren(updates)
    }

    // ══════════════════════════════════════════════════════════════
    // TEACHER PROFILE, PHOTO CROP, SECURITY & APP UPDATES
    // ══════════════════════════════════════════════════════════════
    fun updateTeacherProfileDetails(
        context: Context,
        newName: String,
        newTeacherId: String,
        newDepartment: String
    ) {
        val cleanName = newName.trim().ifBlank { _uiState.value.profile.name }
        val cleanId = newTeacherId.trim().ifBlank { _uiState.value.profile.teacherId }
        val cleanDept = newDepartment.trim().ifBlank { _uiState.value.profile.department }

        val session = SessionManager(context)
        val current = _uiState.value.profile
        session.createLoginSession(
            cleanName,
            current.email,
            cleanId,
            "Teacher/Admin",
            "--",
            current.activeSection,
            current.assignedSections.joinToString(", "),
            current.assignedIntakes,
            current.assignedIntakes,
            cleanDept
        )

        val deptChanged = !sanitizeTeacherDepartment(cleanDept).equals(sanitizeTeacherDepartment(current.department), true)
        val updated = current.copy(
            name = cleanName,
            initials = computeInitials(cleanName),
            teacherId = cleanId,
            department = cleanDept
        )
        _uiState.update { it.copy(profile = updated) }
        syncCanonicalTeacherProfile(updated)
        if (deptChanged) {
            attachSectionListeners(updated.department, updated.activeSection, updated.assignedIntakes)
        }
        showToast("Profile updated")
    }

    fun updateTeacherProfilePhoto(context: Context, croppedUri: Uri) {
        val profile = _uiState.value.profile
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        viewModelScope.launch {
            val base64Data = withContext(Dispatchers.IO) {
                try {
                    val bitmap = context.contentResolver.openInputStream(croppedUri)?.use {
                        BitmapFactory.decodeStream(it)
                    } ?: return@withContext null
                    val scaled = Bitmap.createScaledBitmap(bitmap, 280, 280, true)
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                    "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed encoding cropped photo", e)
                    null
                }
            }
            if (base64Data.isNullOrBlank()) {
                showToast("Failed to save profile photo")
                return@launch
            }

            ProfileImageCacheHelper.saveAndCacheProfileImage(
                context,
                base64Data,
                profile.teacherId,
                profile.email,
                uid
            ) { localPath ->
                val resolved = localPath.ifBlank { base64Data }
                SessionManager(context).setProfileImageUrl(resolved)
                _uiState.update { s -> s.copy(profile = s.profile.copy(profileImageUrl = resolved)) }
            }

            val key = canonicalUserKey(profile)
            dbRef?.child("users")?.child(key)?.child("profileImageUrl")?.setValue(base64Data)
            FirebaseFirestore.getInstance().collection("users").document(key)
                .set(mapOf("profileImageUrl" to base64Data), SetOptions.merge())
            showToast("Profile photo updated")
        }
    }

    fun sendPasswordResetEmail() {
        val email = _uiState.value.profile.email
        if (email.isBlank()) {
            showToast("No email linked to this account")
            return
        }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
            .addOnSuccessListener { showToast("Password reset link sent to $email") }
            .addOnFailureListener { e -> showToast("Reset failed: ${e.localizedMessage}") }
    }

    fun checkForAppUpdates(context: Context, forceCheck: Boolean) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val conn = (URL(GITHUB_LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 10_000
                        setRequestProperty("Accept", "application/vnd.github+json")
                        setRequestProperty("User-Agent", "CRConnect-App")
                    }
                    if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    JSONObject(body)
                } catch (_: Exception) {
                    null
                }
            }
            if (result == null) {
                if (forceCheck) showToast("Could not check updates right now")
                return@launch
            }
            val latestTag = result.optString("tag_name", "").removePrefix("v").trim()
            val htmlUrl = result.optString("html_url", "")
            val notes = result.optString("body", "")
            var apkUrl = ""
            val assets = result.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val dl = asset.optString("browser_download_url", "")
                    if (dl.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = dl
                        break
                    }
                }
            }
            val currentVersion = BuildConfig.VERSION_NAME
            val newer = isVersionNewer(latestTag, currentVersion)
            if (newer) {
                _uiState.update {
                    it.copy(
                        isUpdateAvailable = true,
                        latestVersionName = latestTag,
                        releaseNotes = notes,
                        apkDownloadUrl = apkUrl,
                        updateUrl = htmlUrl
                    )
                }
            } else if (forceCheck) {
                showToast("CRConnect v$currentVersion is up to date")
            }
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(isUpdateAvailable = false) }
    }

    fun downloadAndInstallUpdate(context: Context) {
        val apkUrl = _uiState.value.apkDownloadUrl
        if (apkUrl.isBlank()) {
            val webUrl = _uiState.value.updateUrl
            if (webUrl.isNotBlank()) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {
                    showToast("Unable to open release page")
                }
            }
            return
        }
        val cached = _uiState.value.downloadedApkFile
        if (cached != null && cached.exists() && cached.length() > 0) {
            installApk(context, cached)
            return
        }
        _uiState.update { it.copy(isDownloadingApk = true, downloadProgress = 0f, updateErrorMessage = null) }
        viewModelScope.launch {
            val res = AppUpdateHelper.downloadApk(context, apkUrl) { p, dl, tot ->
                _uiState.update { it.copy(downloadProgress = p, downloadedMb = dl, totalMb = tot) }
            }
            res.fold(
                onSuccess = { file ->
                    _uiState.update { it.copy(isDownloadingApk = false, downloadProgress = 1f, downloadedApkFile = file) }
                    installApk(context, file)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isDownloadingApk = false, updateErrorMessage = err.message ?: "Download failed") }
                }
            )
        }
    }

    private fun installApk(context: Context, file: File) {
        if (!AppUpdateHelper.canInstallPackages(context)) {
            AppUpdateHelper.openInstallPermissionSettings(context)
            showToast("Allow install permission, then tap Install again")
            return
        }
        if (!AppUpdateHelper.launchPackageInstaller(context, file)) {
            showToast("Failed to launch installer")
        }
    }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        if (latest.isBlank()) return false
        val lParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val cParts = current.split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun todayDayCode(): String {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "SAT"
            Calendar.SUNDAY -> "SUN"
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THR"
            Calendar.FRIDAY -> "FRI"
            else -> "SAT"
        }
    }

    private fun normalizeDayCode(raw: String): String {
        val u = raw.trim().uppercase(Locale.ROOT)
        return when {
            u.startsWith("SAT") -> "SAT"
            u.startsWith("SUN") -> "SUN"
            u.startsWith("MON") -> "MON"
            u.startsWith("TUE") -> "TUE"
            u.startsWith("WED") -> "WED"
            u.startsWith("TH") -> "THR"
            u.startsWith("FRI") -> "FRI"
            else -> u
        }
    }

    fun cleanupForLogout() {
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        timerRunnable = null
        detachSectionListeners()
        liveProfileListener?.let { liveProfileRef?.removeEventListener(it) }
        liveProfileListener = null
        isInitialized = false
    }

    override fun onCleared() {
        super.onCleared()
        cleanupForLogout()
    }
}
