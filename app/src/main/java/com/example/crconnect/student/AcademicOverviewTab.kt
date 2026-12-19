package com.example.crconnect.student

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crconnect.ToastHelper
import java.util.Calendar

@Composable
fun AcademicOverviewTab(
    uiState: StudentPortalUiState,
    profile: UserProfileModel,
    classMap: Map<Int, List<ClassModel>>,
    onUpdateCgpa: (String) -> Unit = {},
    onUpdateSection: (String) -> Unit = {},
    onUpdateAdvisorInfo: (String, String) -> Unit = { _, _ -> },
    onUpdateCurrentTerm: (String) -> Unit = {},
    onRefreshHistory: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Local dialog visibility states
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var showTermDialog by remember { mutableStateOf(false) }
    var showSectionDialog by remember { mutableStateOf(false) }
    var showCgpaDialog by remember { mutableStateOf(false) }
    var showAdvisorPage by remember { mutableStateOf(false) }
    var showAdvisorEditDialog by remember { mutableStateOf(false) }
    var showAttendanceSubPage by remember { mutableStateOf(false) }

    // Dialog Input states
    var newCourseCodeInput by remember { mutableStateOf("") }
    var newCourseFacultyInput by remember { mutableStateOf("") }
    var cgpaInput by remember(profile.cgpa) { mutableStateOf(profile.cgpa.ifBlank { "3.30" }) }
    val fixedIntakeDisplay = profile.intake.ifBlank { "--" }
    var sectionInput by remember(profile.section) { mutableStateOf(profile.section.ifBlank { "6" }) }
    var advisorNameInput by remember(profile.advisorName) { mutableStateOf(if (profile.advisorName.isNotBlank() && profile.advisorName != "--") profile.advisorName else "") }
    var advisorEmailInput by remember(profile.advisorEmail) { mutableStateOf(if (profile.advisorEmail.isNotBlank() && profile.advisorEmail != "--") profile.advisorEmail else "") }
    var customTermInput by remember(profile.currentTerm) { mutableStateOf(profile.currentTerm.ifBlank { "Fall '26" }) }

    val advNameDisplay = resolveDisplayAdvisorName(profile.advisorName)
    val advEmailDisplay = resolveDisplayAdvisorEmail(profile.advisorEmail)
    val hasAdvisorAssigned = advNameDisplay != "Not Set"
    val hasValidAdvisorEmail = advEmailDisplay != "Not Set" && advEmailDisplay.contains("@")
    val deptFull = profile.department.ifBlank { "Department of CSE, BUBT" }
    val deptShort = if (deptFull.contains("CSE", ignoreCase = true)) "CSE, BUBT" else deptFull

    val glassCardBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xF018243D), Color(0xF50E1629)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFAFFFFFF), Color(0xF5F8FAFC)))
    }
    val glassCardBorder = if (isDark) {
        Brush.verticalGradient(listOf(Color(0x4094A3B8), Color(0x1A334155)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
    }

    // Manual Courses persistence (unified across Academics & Profile)
    val coursePrefs = remember { context.getSharedPreferences(MANUAL_COURSES_PREFS, Context.MODE_PRIVATE) }
    var manualCoursesList by remember {
        val primary = coursePrefs.getStringSet(KEY_MANUAL_COURSES, emptySet()) ?: emptySet()
        val legacyPrefs = context.getSharedPreferences("academic_courses_prefs", Context.MODE_PRIVATE)
        val legacy = legacyPrefs.getStringSet(KEY_MANUAL_COURSES, emptySet()) ?: emptySet()
        val merged = (primary + legacy).toList()
        if (legacy.isNotEmpty()) {
            coursePrefs.edit().putStringSet(KEY_MANUAL_COURSES, merged.toSet()).apply()
            legacyPrefs.edit().remove(KEY_MANUAL_COURSES).apply()
        }
        mutableStateOf(merged)
    }

    // Dynamic Attendance Calculation from classMap up to current day & time
    val allClassesWithDay = classMap.flatMap { (dayIdx, classes) ->
        classes.map { dayIdx to it }
    }
    val evaluatedClasses = allClassesWithDay.filter { (dayIdx, item) ->
        val status = getClassTimingStatus(dayIdx, item.timeSlot)
        status == ClassTimingStatus.PAST || item.attendanceState != null
    }
    val attendedClasses = evaluatedClasses.filter { (dayIdx, item) ->
        getEffectiveAttendanceState(dayIdx, item) == "attended"
    }
    val missedClasses = evaluatedClasses.filter { (dayIdx, item) ->
        getEffectiveAttendanceState(dayIdx, item) == "missed"
    }
    val dynamicAttendancePct = if (evaluatedClasses.isNotEmpty()) {
        ((attendedClasses.size.toFloat() / evaluatedClasses.size) * 100).toInt()
    } else {
        0
    }

    val fullProgress = if (evaluatedClasses.isNotEmpty()) dynamicAttendancePct / 100f else 0f
    val fullAnimatedProgress by animateFloatAsState(
        targetValue = fullProgress,
        animationSpec = tween(durationMillis = 600),
        label = "academicOverviewProgress"
    )

    // Combined course list: routine courses + manually added courses
    val enrolledCourseList = remember(classMap, manualCoursesList) {
        val fromRoutine = classMap.values.flatten()
            .groupBy { normalizeCourseCode(it.courseName) }
            .mapNotNull { (code, classes) ->
                if (code.isBlank()) null
                else {
                    val first = classes.first()
                    val teacher = first.courseName.substringAfter("(", "").substringBefore(")", "").trim()
                    CourseDisplayItem(code = code, faculty = teacher, weeklyClasses = classes.size, isManual = false)
                }
            }

        val fromManual = manualCoursesList.map { raw ->
            val code = normalizeCourseCode(raw)
            val teacher = raw.substringAfter("(", "").substringBefore(")", "").trim()
            val displayCode = if (code.isNotBlank()) code else raw
            CourseDisplayItem(code = displayCode, faculty = teacher, weeklyClasses = 0, isManual = true)
        }.filter { manualItem -> fromRoutine.none { it.code.equals(manualItem.code, true) } }

        (fromRoutine + fromManual).sortedBy { it.code }
    }

    // Main Scrollable Screen
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Academic Overview",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Attendance, Term, Courses & CGPA",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1. Hero Academic Performance / Attendance Card (matching RoutineTab vibrant blue gradient)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color.White.copy(alpha = if (isDark) 0.16f else 0.28f)),
            shadowElevation = if (isDark) 0.dp else 12.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            if (isDark) {
                                listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
                            } else {
                                listOf(Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF0066FF))
                            }
                        )
                    )
            ) {
                // Decorative translucent circles matching RoutineTab hero card
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 28.dp, y = (-26).dp)
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-24).dp, y = 30.dp)
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Row: Tag & Term Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "BUBT ACADEMIC REPORT",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f),
                                letterSpacing = 0.8.sp
                            )
                        }

                        // Clickable Active Term Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showTermDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = profile.currentTerm.ifBlank { "Fall '26" },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Term",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }

                    // Attendance Status & Single Radial Gauge Row (no duplicate 0%)
                    val isNewWeek = evaluatedClasses.isEmpty()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Weekly Attendance",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.78f)
                            )

                            Text(
                                text = when {
                                    isNewWeek -> "New Week Cycle"
                                    dynamicAttendancePct >= 75 -> "Good Standing"
                                    else -> "Needs Attention"
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isNewWeek -> Color(0xFF93C5FD)
                                                    dynamicAttendancePct >= 75 -> Color(0xFF4ADE80)
                                                    else -> Color(0xFFFCA5A5)
                                                }
                                            )
                                    )
                                    Text(
                                        text = if (isNewWeek) {
                                            "Awaiting first class"
                                        } else {
                                            "${attendedClasses.size} attended · ${missedClasses.size} missed"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Radial Gauge (single percentage display)
                        AttendanceRadialGauge(
                            progress = fullAnimatedProgress,
                            percentage = dynamicAttendancePct,
                            isDark = true,
                            isNewWeek = isNewWeek,
                            onDarkSurface = true,
                            modifier = Modifier.size(92.dp)
                        )
                    }

                    // Clean 2-Item Bottom Strip (Enrolled Courses + 75% Target Calculator)
                    val targetAdvice = calculateAttendanceTargetAdvice(
                        attended = attendedClasses.size,
                        total = evaluatedClasses.size
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${enrolledCourseList.size} Courses",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = targetAdvice.summaryText,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isNewWeek || targetAdvice.isSafe) Color(0xFFBBF7D0) else Color(0xFFFECACA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Attendance Records & History Action Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(glassCardBg)
                .border(1.dp, glassCardBorder, RoundedCornerShape(20.dp))
                .clickable { showAttendanceSubPage = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF2563EB).copy(alpha = if (isDark) 0.2f else 0.12f))
                        .border(1.dp, Color(0xFF2563EB).copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = "Attendance Records",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Attendance Records & History",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Subject-wise log, calendar & full records",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0x1A2563EB) else Color(0x102563EB),
                    border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
            }
        }

        // 3. Enrolled Courses Breakdown Section (Unified Modern Accordion Card)
        var isEnrolledCoursesExpanded by remember { mutableStateOf(false) }
        val arrowRotation by animateFloatAsState(
            targetValue = if (isEnrolledCoursesExpanded) 180f else 0f,
            animationSpec = tween(durationMillis = 220),
            label = "enrolledCoursesArrowRotation"
        )
        val accentPurple = Color(0xFF8B5CF6)
        val accentLightPurple = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
        val totalWeeklyClasses = remember(enrolledCourseList) { enrolledCourseList.sumOf { it.weeklyClasses } }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(glassCardBg)
                .border(1.dp, glassCardBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row (Clickable anywhere to expand/collapse)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isEnrolledCoursesExpanded = !isEnrolledCoursesExpanded
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category Icon Box with gradient & soft ambient glow
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accentPurple.copy(alpha = if (isDark) 0.28f else 0.16f),
                                        Color(0xFF6366F1).copy(alpha = if (isDark) 0.16f else 0.08f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        accentPurple.copy(alpha = 0.45f),
                                        Color(0xFF6366F1).copy(alpha = 0.2f)
                                    )
                                ),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Enrolled Courses",
                            tint = accentLightPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Title & Dynamic Subtitle (clean 2-line hierarchy, zero wrapping)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Enrolled Courses",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (enrolledCourseList.isEmpty()) {
                                "No courses added yet"
                            } else {
                                "${enrolledCourseList.size} courses · $totalWeeklyClasses classes/wk"
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Right Actions: Perfectly color-coordinated + Add button & Chevron
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showAddCourseDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = accentPurple.copy(alpha = if (isDark) 0.2f else 0.1f),
                            border = BorderStroke(
                                1.dp,
                                accentPurple.copy(alpha = if (isDark) 0.45f else 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Course",
                                    tint = accentLightPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Add",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentLightPurple
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isDark) Color(0x1A8B5CF6) else Color(0x108B5CF6),
                            border = BorderStroke(1.dp, accentPurple.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isEnrolledCoursesExpanded) "Collapse" else "Expand",
                                tint = accentLightPurple,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = arrowRotation }
                            )
                        }
                    }
                }

                // Unique Feature: Compact Course Preview Strip when collapsed
                AnimatedVisibility(
                    visible = !isEnrolledCoursesExpanded && enrolledCourseList.isNotEmpty(),
                    enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        enrolledCourseList.take(3).forEach { course ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) Color(0xFF1E283E) else Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF2E3D5B) else Color(0xFFCBD5E1))
                            ) {
                                Text(
                                    text = course.code,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (enrolledCourseList.size > 3) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentPurple.copy(alpha = if (isDark) 0.18f else 0.1f),
                                border = BorderStroke(1.dp, accentPurple.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "+${enrolledCourseList.size - 3} more",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentLightPurple,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Smooth Detailed Content (Expanded View)
                AnimatedVisibility(
                    visible = isEnrolledCoursesExpanded,
                    enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(200)),
                    exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(animationSpec = tween(200))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            color = if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                            thickness = 1.dp
                        )

                        if (enrolledCourseList.isNotEmpty()) {
                            val palette = listOf(
                                Color(0xFF2563EB),
                                Color(0xFF7C3AED),
                                Color(0xFF059669),
                                Color(0xFFD97706),
                                Color(0xFFE11D48),
                                Color(0xFF0891B2)
                            )

                            enrolledCourseList.forEachIndexed { index, item ->
                                val color = palette[index % palette.size]

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Left: Course Icon + Course Code
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(color.copy(alpha = if (isDark) 0.2f else 0.12f))
                                                    .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.School,
                                                    contentDescription = null,
                                                    tint = color,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            Text(
                                                text = item.code,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        // Center/Right: Faculty Pill
                                        if (item.faculty.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = color.copy(alpha = if (isDark) 0.18f else 0.1f),
                                                border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = color,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = "Faculty ${item.faculty}",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = color
                                                    )
                                                }
                                            }
                                        }

                                        // Right: Load / Manual Badge
                                        if (item.isManual) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFF8B5CF6).copy(alpha = if (isDark) 0.2f else 0.12f),
                                                    border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.3f))
                                                ) {
                                                    Text(
                                                        text = "Manual",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF8B5CF6),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val updated = manualCoursesList.filter {
                                                            !it.startsWith(item.code, ignoreCase = true)
                                                        }
                                                        manualCoursesList = updated
                                                        coursePrefs.edit().putStringSet("manual_courses_list", updated.toSet()).apply()
                                                        ToastHelper.show(context, "Removed ${item.code}")
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Remove",
                                                        tint = Color(0xFFEF4444),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isDark) Color(0x1AFFFFFF) else Color(0x0A000000)
                                            ) {
                                                Text(
                                                    text = "${item.weeklyClasses} cl/wk",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "No courses enrolled yet. Tap '+ Add' above to enroll.",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. 3-Column Bento Stat Tiles (CGPA, Intake & Sec, Active Term)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AcademicBentoTile(
                title = "CGPA",
                value = profile.cgpa.ifBlank { "3.30" },
                subtitle = "Scale 4.00",
                accentColor = Color(0xFFF59E0B),
                isDark = isDark,
                onClick = { showCgpaDialog = true },
                modifier = Modifier.weight(1f)
            )
            AcademicBentoTile(
                title = "INTAKE",
                value = "${profile.intake.ifBlank { "--" }} · ${profile.section.ifBlank { "--" }}",
                subtitle = deptShort,
                accentColor = Color(0xFF0066FF),
                isDark = isDark,
                onClick = { showSectionDialog = true },
                modifier = Modifier.weight(1f)
            )
            AcademicBentoTile(
                title = "TERM",
                value = profile.currentTerm.ifBlank { "Fall '26" },
                subtitle = "Active",
                accentColor = Color(0xFF7C3AED),
                isDark = isDark,
                onClick = { showTermDialog = true },
                modifier = Modifier.weight(1f)
            )
        }

        // 5. Academic Advisor Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(glassCardBg)
                .border(1.dp, glassCardBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // Advisor Section Header & Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF059669).copy(alpha = if (isDark) 0.2f else 0.12f))
                                .border(1.dp, Color(0xFF059669).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupervisorAccount,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Academic Advisor",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Assigned faculty mentor",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (hasAdvisorAssigned) {
                            Color(0xFF059669).copy(alpha = if (isDark) 0.18f else 0.1f)
                        } else {
                            Color(0xFF0066FF).copy(alpha = if (isDark) 0.18f else 0.1f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (hasAdvisorAssigned) Color(0xFF059669).copy(alpha = 0.3f) else Color(0xFF0066FF).copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.clickable {
                            if (hasAdvisorAssigned) {
                                showAdvisorPage = true
                            } else {
                                showAdvisorEditDialog = true
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (hasAdvisorAssigned) "● Active" else "Set Advisor",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasAdvisorAssigned) Color(0xFF059669) else Color(0xFF3B82F6)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (hasAdvisorAssigned) Color(0xFF059669) else Color(0xFF3B82F6),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                if (!hasAdvisorAssigned) {
                    // Clean Unset Empty State (no fake details or broken mailto:Not Set)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAdvisorEditDialog = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0x143B82F6) else Color(0x0D0066FF),
                        border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "No advisor assigned yet",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap to add your faculty advisor's name & email",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Advisor",
                                tint = Color(0xFF3B82F6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0x1AFFFFFF) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (isDark) Color(0x24FFFFFF) else Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = advNameDisplay,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF0066FF).copy(alpha = if (isDark) 0.2f else 0.1f),
                                    border = BorderStroke(1.dp, Color(0xFF0066FF).copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = deptShort,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFF60A5FA) else Color(0xFF0284C7),
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = deptFull,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (hasValidAdvisorEmail) {
                                Text(
                                    text = advEmailDisplay,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF),
                                    modifier = Modifier.clickable {
                                        try {
                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$advEmailDisplay"))
                                            context.startActivity(Intent.createChooser(intent, "Email Academic Advisor"))
                                        } catch (e: Exception) {
                                            ToastHelper.show(context, "No email app found")
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (hasValidAdvisorEmail) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                try {
                                                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$advEmailDisplay"))
                                                    context.startActivity(Intent.createChooser(intent, "Email Advisor"))
                                                } catch (e: Exception) {
                                                    ToastHelper.show(context, "No email app found")
                                                }
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF059669).copy(alpha = if (isDark) 0.2f else 0.1f),
                                        border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = null,
                                                tint = Color(0xFF10B981),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Email Advisor",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF10B981)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showAdvisorEditDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isDark) Color(0x1AFFFFFF) else Color(0xFFE2E8F0),
                                    border = BorderStroke(1.dp, if (isDark) Color(0x28FFFFFF) else Color(0xFFCBD5E1))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Edit Advisor",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom clearance for floating bottom bar
        Spacer(modifier = Modifier.height(100.dp))
    }

    // Modal Dialogs
    if (showAddCourseDialog) {
        ModernGlassModal(
            onDismissRequest = { showAddCourseDialog = false },
            icon = Icons.Default.School,
            iconTint = Color(0xFF0066FF),
            iconBg = if (isDark) Color(0x260066FF) else Color(0x180066FF),
            title = "Add Enrolled Course",
            subtitle = "Manually add an active course to your overview",
            isDark = isDark,
            confirmText = "Add Course",
            confirmGradient = listOf(Color(0xFF0066FF), Color(0xFF0052CC)),
            onConfirm = {
                val cleanCode = newCourseCodeInput.trim()
                if (cleanCode.isNotBlank()) {
                    val cleanFaculty = newCourseFacultyInput.trim()
                    val fullEntry = if (cleanFaculty.isNotBlank()) "$cleanCode ($cleanFaculty)" else cleanCode
                    val updated = (manualCoursesList + fullEntry).distinct()
                    manualCoursesList = updated
                    coursePrefs.edit().putStringSet("manual_courses_list", updated.toSet()).apply()
                    newCourseCodeInput = ""
                    newCourseFacultyInput = ""
                    showAddCourseDialog = false
                    ToastHelper.show(context, "Course added successfully")
                } else {
                    ToastHelper.show(context, "Please enter a course code")
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = newCourseCodeInput,
                    onValueChange = { newCourseCodeInput = it },
                    singleLine = true,
                    placeholder = { Text("e.g. CSE 311, CSE 400", fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp) },
                    label = { Text("Course Code / Name", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Color(0xFF0066FF),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF0066FF),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newCourseFacultyInput,
                    onValueChange = { newCourseFacultyInput = it },
                    singleLine = true,
                    placeholder = { Text("e.g. NAA, MJ, AAG (Optional)", fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp) },
                    label = { Text("Faculty Initial (Optional)", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFF0066FF),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF0066FF),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick course preset suggestions
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "POPULAR CSE COURSES",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0066FF),
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CSE 311", "CSE 312", "CSE 323", "CSE 400").forEach { preset ->
                            val isSelected = newCourseCodeInput.trim() == preset
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF0066FF) else (if (isDark) Color(0xFF1E283A) else Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFF0066FF) else (if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0))),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        newCourseCodeInput = preset
                                    }
                            ) {
                                Box(modifier = Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preset,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCgpaDialog) {
        ModernGlassModal(
            onDismissRequest = { showCgpaDialog = false },
            icon = Icons.Default.WorkspacePremium,
            iconTint = Color(0xFFF59E0B),
            iconBg = if (isDark) Color(0x26F59E0B) else Color(0x18F59E0B),
            title = "Update CGPA",
            subtitle = "Enter your current cumulative GPA",
            isDark = isDark,
            confirmText = "Save CGPA",
            confirmGradient = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
            onConfirm = {
                if (cgpaInput.isNotBlank()) {
                    onUpdateCgpa(cgpaInput.trim())
                    showCgpaDialog = false
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = cgpaInput,
                    onValueChange = { cgpaInput = it },
                    singleLine = true,
                    placeholder = { Text("e.g. 3.50", fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp) },
                    trailingIcon = { Text("/ 4.00", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFFF59E0B),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick presets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "QUICK SELECT PRESET",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B),
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("3.00", "3.25", "3.50", "3.75", "4.00").forEach { preset ->
                            val isSelected = cgpaInput.trim() == preset
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFF59E0B) else (if (isDark) Color(0xFF1E283A) else Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFFF59E0B) else (if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0))),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        cgpaInput = preset
                                    }
                            ) {
                                Box(modifier = Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preset,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSectionDialog) {
        ModernGlassModal(
            onDismissRequest = { showSectionDialog = false },
            icon = Icons.Default.Badge,
            iconTint = Color(0xFF0066FF),
            iconBg = if (isDark) Color(0x260066FF) else Color(0x180066FF),
            title = "Update Section",
            subtitle = "Intake is fixed from registration/scan",
            isDark = isDark,
            confirmText = "Save Section",
            confirmGradient = listOf(Color(0xFF0066FF), Color(0xFF0052CC)),
            onConfirm = {
                if (sectionInput.isNotBlank()) {
                    onUpdateSection(sectionInput.trim())
                    showSectionDialog = false
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fixedIntakeDisplay,
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text("Intake Number (Fixed)", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledContainerColor = if (isDark) Color(0xFF151D2B) else Color(0xFFF1F5F9),
                        disabledBorderColor = if (isDark) Color(0x22FFFFFF) else Color(0xFFE2E8F0),
                        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sectionInput,
                    onValueChange = { sectionInput = it },
                    label = { Text("Section", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF0066FF),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showAdvisorEditDialog) {
        ModernGlassModal(
            onDismissRequest = { showAdvisorEditDialog = false },
            icon = Icons.Default.Person,
            iconTint = Color(0xFF059669),
            iconBg = if (isDark) Color(0x26059669) else Color(0x18059669),
            title = if (hasAdvisorAssigned) "Edit Academic Advisor" else "Set Academic Advisor",
            subtitle = "Faculty advisor name & official email",
            isDark = isDark,
            confirmText = "Save Advisor",
            confirmGradient = listOf(Color(0xFF059669), Color(0xFF047857)),
            onConfirm = {
                val cleanName = advisorNameInput.trim()
                val cleanEmail = advisorEmailInput.trim()
                if (cleanName.isBlank()) {
                    ToastHelper.show(context, "Please enter advisor name")
                } else if (cleanEmail.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                    ToastHelper.show(context, "Please enter a valid email address")
                } else {
                    onUpdateAdvisorInfo(cleanName, cleanEmail)
                    showAdvisorEditDialog = false
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = advisorNameInput,
                    onValueChange = { advisorNameInput = it },
                    label = { Text("Advisor Full Name", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF059669),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = advisorEmailInput,
                    onValueChange = { advisorEmailInput = it },
                    label = { Text("Advisor Email (Optional)", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF059669),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showTermDialog) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val shortYearCurrent = (currentYear % 100).toString()
        val shortYearNext = ((currentYear + 1) % 100).toString()

        val activeTermOptions = listOf(
            "Spring '$shortYearCurrent",
            "Summer '$shortYearCurrent",
            "Fall '$shortYearCurrent",
            "Spring '$shortYearNext"
        )

        ModernGlassModal(
            onDismissRequest = { showTermDialog = false },
            icon = Icons.Default.School,
            iconTint = Color(0xFF7C3AED),
            iconBg = if (isDark) Color(0x267C3AED) else Color(0x187C3AED),
            title = "Update Current Term",
            subtitle = "Select or enter your active semester",
            isDark = isDark,
            confirmText = "Save Term",
            confirmGradient = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9)),
            onConfirm = {
                if (customTermInput.isNotBlank()) {
                    onUpdateCurrentTerm(customTermInput.trim())
                    showTermDialog = false
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = customTermInput,
                    onValueChange = { customTermInput = it },
                    singleLine = true,
                    placeholder = { Text("e.g. Spring '$shortYearCurrent, Fall '$shortYearCurrent", fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Color(0xFF7C3AED),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        unfocusedContainerColor = if (isDark) Color(0xFF1E283A) else Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF7C3AED),
                        unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ACTIVE SEMESTERS",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED),
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeTermOptions.forEach { opt ->
                            val isSelected = customTermInput.trim() == opt
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF7C3AED) else (if (isDark) Color(0xFF1E283A) else Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFF7C3AED) else (if (isDark) Color(0x33FFFFFF) else Color(0xFFE2E8F0))),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        customTermInput = opt
                                    }
                            ) {
                                Box(modifier = Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = opt,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdvisorPage) {
        FullScreenSubPageDialog(
            onDismissRequest = { showAdvisorPage = false },
            isDark = isDark
        ) {
            BackHandler { showAdvisorPage = false }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        onClick = { showAdvisorPage = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Academic Advisor Profile",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF059669).copy(alpha = if (isDark) 0.2f else 0.12f),
                        border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.3f)),
                        onClick = { showAdvisorEditDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Advisor",
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                        }
                    }
                }

                // Advisor Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isDark) Color(0xFF131B2E) else Color.White,
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0)),
                    shadowElevation = if (isDark) 0.dp else 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF059669).copy(alpha = 0.15f))
                                    .border(1.5.dp, Color(0xFF059669).copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = advNameDisplay,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (hasAdvisorAssigned) "Academic Advisor" else "No advisor assigned",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = deptFull,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(if (isDark) Color(0x1AFFFFFF) else Color(0x0F000000))
                        )

                        // Contact Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = hasValidAdvisorEmail) {
                                    try {
                                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:$advEmailDisplay")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Email Academic Advisor"))
                                    } catch (e: Exception) {
                                        ToastHelper.show(context, "No email app found")
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0066FF).copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color(0xFF0066FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Official Email",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = advEmailDisplay,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0066FF)
                                )
                            }
                        }

                        // Send Email Button
                        Button(
                            onClick = {
                                if (!hasValidAdvisorEmail) return@Button
                                try {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$advEmailDisplay")
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Email Academic Advisor"))
                                } catch (e: Exception) {
                                    ToastHelper.show(context, "No email app found")
                                }
                            },
                            enabled = hasValidAdvisorEmail,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                        ) {
                            Icon(imageVector = Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Send Email to Advisor",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAttendanceSubPage) {
        FullScreenSubPageDialog(
            onDismissRequest = { showAttendanceSubPage = false },
            isDark = isDark
        ) {
            BackHandler { showAttendanceSubPage = false }
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        onClick = { showAttendanceSubPage = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Attendance Records",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Weekly status & detailed breakdown",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                AttendanceTab(
                    uiState = uiState,
                    onRefreshHistory = onRefreshHistory
                )
            }
        }
    }
}

@Composable
private fun AcademicBentoTile(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xF018243D), Color(0xF50E1629)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFAFFFFFF), Color(0xF5F8FAFC)))
    }
    val tileBorder = if (isDark) {
        Brush.verticalGradient(listOf(Color(0x4094A3B8), Color(0x1A334155)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tileBg)
            .border(1.dp, tileBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 0.6.sp
                )
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit $title",
                    tint = accentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(11.dp)
                )
            }

            Text(
                text = value,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

