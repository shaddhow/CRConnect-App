package com.example.crconnect.teacher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crconnect.student.GlassySmoothSwitch
import com.example.crconnect.student.LocalIsDarkTheme
import com.example.crconnect.student.PlusJakartaSansFontFamily
import com.example.crconnect.student.computeDayStripPillOffsetDp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ROUTINE_DAYS = listOf(
    "SAT" to "Sat",
    "SUN" to "Sun",
    "MON" to "Mon",
    "TUE" to "Tue",
    "WED" to "Wed",
    "THR" to "Thu",
    "FRI" to "Fri"
)

@Composable
fun TeacherHomeTab(
    uiState: TeacherPortalUiState,
    onNavigateToTab: (Int) -> Unit,
    onOpenManageSections: () -> Unit,
    onPostNotice: (title: String, body: String, category: NoticeCategory, isPinned: Boolean) -> Unit,
    onTogglePinNotice: (TeacherNoticeItem) -> Unit,
    onDeleteNotice: (TeacherNoticeItem) -> Unit,
    onSelectRoutineDay: (String) -> Unit,
    onSaveOrUpdateClass: (existingId: String?, day: String, course: String, room: String, startTime: String, endTime: String, notifyStudents: Boolean) -> Unit,
    onToggleCancelClass: (TeacherRoutineClassItem) -> Unit,
    onDeleteClass: (TeacherRoutineClassItem) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF131C31) else Color.White
    val cardBorder = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var noticeTitle by remember { mutableStateOf("") }
    var noticeBody by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(NoticeCategory.GENERAL) }
    var pinNotice by remember { mutableStateOf(false) }

    var editingClassItem by remember { mutableStateOf<TeacherRoutineClassItem?>(null) }
    var isClassDialogOpen by remember { mutableStateOf(false) }

    val activeCrNames = remember(uiState.students) {
        uiState.students.filter { it.isCr }.map { it.name }
    }
    val dayClasses = remember(uiState.sectionRoutine, uiState.selectedRoutineDay) {
        uiState.sectionRoutine.filter { it.day.equals(uiState.selectedRoutineDay, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. EXECUTIVE HERO CARD (Election Live vs Classroom Overview)
        val heroBrush = if (uiState.isGateOpen) {
            Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF0284C7)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF4F46E5)))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = Color(0x441D4ED8), spotColor = Color(0x441D4ED8))
                .clip(RoundedCornerShape(26.dp))
                .background(heroBrush)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isGateOpen) Color(0xFF6EE7B7) else Color.White)
                        )
                        Text(
                            text = if (uiState.isGateOpen) {
                                "LIVE CR ELECTION · ${uiState.timerStatus.uppercase(Locale.ROOT)}"
                            } else if (uiState.profile.activeSection.isNotBlank()) {
                                "${sanitizeTeacherDepartment(uiState.profile.department)} · SECTION ${uiState.profile.activeSection}"
                            } else {
                                "CLASSROOM WORKSPACE"
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    if (uiState.isGateOpen) {
                        Text(
                            text = uiState.timerText,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                if (uiState.profile.activeSection.isBlank()) {
                    Text(
                        text = "Assign Your Teaching Section",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Set your assigned sections and intake once to unlock student directory, notices, routine sync, and CR elections.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Button(
                        onClick = onOpenManageSections,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Configure Sections & Intake",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8)
                        )
                    }
                } else if (uiState.isGateOpen) {
                    Text(
                        text = "Section ${uiState.profile.activeSection} Voting in Progress",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMiniMetric("Votes Cast", "${maxOf(uiState.totalVotes, uiState.voterCount)}", Modifier.weight(1f))
                        HeroMiniMetric("Turnout", "${uiState.turnoutPct}%", Modifier.weight(1f))
                        HeroMiniMetric("Candidates", "${uiState.candidates.size}", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { onNavigateToTab(1) }
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.HowToVote, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Open Live Election Console",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                    }
                } else {
                    Text(
                        text = "Section ${uiState.profile.activeSection} Overview",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    val crSubtitle = when {
                        activeCrNames.isNotEmpty() -> "Current CR: ${activeCrNames.joinToString(", ")}"
                        else -> "No CR assigned yet · Tap Students or start an election"
                    }
                    Text(
                        text = crSubtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMiniMetric("Students", "${uiState.students.size}", Modifier.weight(1f)) {
                            onNavigateToTab(2)
                        }
                        HeroMiniMetric("Notices", "${uiState.notices.size}", Modifier.weight(1f))
                        HeroMiniMetric("Classes", "${uiState.sectionRoutine.size}", Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. QUICK NOTICE & ALERT BROADCASTER CARD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x1F2563EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = "Section Notice Broadcaster",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink
                        )
                        Text(
                            text = "Instant push & in-app alert to Section ${uiState.profile.activeSection.ifBlank { "--" }}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = mute
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NoticeCategory.values().forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) Color(0xFF2563EB)
                                else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                            )
                            .clickable {
                                selectedCategory = cat
                                if (noticeTitle.isBlank()) {
                                    noticeTitle = when (cat) {
                                        NoticeCategory.CT_QUIZ -> "Class Test / Quiz Notice"
                                        NoticeCategory.CLASS_CANCELLED -> "Class Cancelled Today"
                                        NoticeCategory.ROOM_CHANGE -> "Room Change Update"
                                        NoticeCategory.URGENT -> "Urgent Section Notice"
                                        NoticeCategory.GENERAL -> ""
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = cat.label,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else mute
                        )
                    }
                }
            }

            OutlinedTextField(
                value = noticeTitle,
                onValueChange = { noticeTitle = it },
                label = { Text("Notice Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = noticeBody,
                onValueChange = { noticeBody = it },
                label = { Text("Write announcement details for students...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassySmoothSwitch(checked = pinNotice, onCheckedChange = { pinNotice = it })
                    Text(
                        text = "Pin to top",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = mute
                    )
                }

                Button(
                    onClick = {
                        onPostNotice(noticeTitle, noticeBody, selectedCategory, pinNotice)
                        if (noticeTitle.isNotBlank() && noticeBody.isNotBlank()) {
                            noticeTitle = ""
                            noticeBody = ""
                            pinNotice = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Send Notice",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (uiState.notices.isNotEmpty()) {
                val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Recent Section Notices (${uiState.notices.size})",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )
                uiState.notices.take(4).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (item.isPinned) {
                                    Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                }
                                Text(
                                    text = item.title,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = item.body,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = mute,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val tsText = if (item.timestamp > 0L) fmt.format(Date(item.timestamp)) else "Just now"
                            Text(
                                text = "${item.sender} · $tsText",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.5.sp,
                                color = mute.copy(alpha = 0.8f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePinNotice(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Toggle pin",
                                    tint = if (item.isPinned) Color(0xFFF59E0B) else mute,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onDeleteNotice(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete notice",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. SECTION CLASS ROUTINE & LIVE CANCEL / ROOM SYNC CARD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x1F10B981)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = "Section Schedule & Live Alerts",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink
                        )
                        Text(
                            text = "Cancel class or update room in real time",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = mute
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1F2563EB))
                        .clickable {
                            editingClassItem = null
                            isClassDialogOpen = true
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Add",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }

            // Smooth 7-Day Sliding-Pill Strip (matching Student RoutineTab physics!)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val gap = 4.dp
                val count = ROUTINE_DAYS.size
                val slotWidth = ((maxWidth - gap * (count - 1)) / count).coerceAtLeast(0.dp)
                val selectedIdx = ROUTINE_DAYS.indexOfFirst { it.first.equals(uiState.selectedRoutineDay, true) }.coerceAtLeast(0)
                val pillOffset by animateDpAsState(
                    targetValue = computeDayStripPillOffsetDp(maxWidth.value, gap.value, count, selectedIdx).dp,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 220f),
                    label = "teacherRoutineDayPill"
                )

                Box(modifier = Modifier.matchParentSize()) {
                    Box(
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2563EB))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    ROUTINE_DAYS.forEach { (code, label) ->
                        val active = code.equals(uiState.selectedRoutineDay, true)
                        val countForDay = uiState.sectionRoutine.count { it.day.equals(code, true) }
                        val fg by animateColorAsState(
                            targetValue = if (active) Color.White else mute,
                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                            label = "tDayFg_$code"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectRoutineDay(code) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            countForDay == 0 -> Color.Transparent
                                            active -> Color.White
                                            else -> Color(0xFF2563EB)
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = uiState.selectedRoutineDay to dayClasses,
                transitionSpec = {
                    fadeIn(tween(260)).togetherWith(fadeOut(tween(180)))
                },
                label = "teacherRoutineDayClasses"
            ) { (_, classes) ->
                if (classes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC))
                            .padding(vertical = 20.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No classes published on this day for Section ${uiState.profile.activeSection.ifBlank { "--" }}.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            color = mute
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        classes.forEach { cls ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC))
                                    .border(
                                        width = 1.dp,
                                        color = if (cls.isCancelledToday) Color(0x66EF4444) else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = cls.course,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cls.isCancelledToday) Color(0xFFEF4444) else ink,
                                        textDecoration = if (cls.isCancelledToday) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${cls.startTime} - ${cls.endTime} · ${cls.room}",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = mute
                                    )
                                    if (cls.isCancelledToday) {
                                        Text(
                                            text = "CANCELLED TODAY",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFEF4444)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (cls.isCancelledToday) Color(0x2210B981) else Color(0x22EF4444))
                                            .clickable { onToggleCancelClass(cls) }
                                            .padding(horizontal = 9.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (cls.isCancelledToday) Icons.Default.CheckCircle else Icons.Default.Block,
                                                contentDescription = null,
                                                tint = if (cls.isCancelledToday) Color(0xFF10B981) else Color(0xFFEF4444),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (cls.isCancelledToday) "Restore" else "Cancel",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (cls.isCancelledToday) Color(0xFF10B981) else Color(0xFFEF4444)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                editingClassItem = cls
                                                isClassDialogOpen = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit class", tint = mute, modifier = Modifier.size(15.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .clickable { onDeleteClass(cls) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete class", tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(90.dp))
    }

    if (isClassDialogOpen) {
        SectionClassEditDialog(
            initialDay = editingClassItem?.day ?: uiState.selectedRoutineDay,
            editingItem = editingClassItem,
            onDismiss = { isClassDialogOpen = false },
            onSave = { day, course, room, start, end, notify ->
                onSaveOrUpdateClass(editingClassItem?.id, day, course, room, start, end, notify)
                isClassDialogOpen = false
            }
        )
    }
}

@Composable
private fun HeroMiniMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
private fun SectionClassEditDialog(
    initialDay: String,
    editingItem: TeacherRoutineClassItem?,
    onDismiss: () -> Unit,
    onSave: (day: String, course: String, room: String, startTime: String, endTime: String, notifyStudents: Boolean) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val surfaceBg = if (isDark) Color(0xFF111827) else Color.White
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

    var day by remember { mutableStateOf(initialDay) }
    var course by remember { mutableStateOf(editingItem?.course.orEmpty()) }
    var room by remember { mutableStateOf(editingItem?.room.orEmpty()) }
    var startTime by remember { mutableStateOf(editingItem?.startTime ?: "08:15 AM") }
    var endTime by remember { mutableStateOf(editingItem?.endTime ?: "09:45 AM") }
    var notifyStudents by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = surfaceBg
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingItem == null) "Publish Section Class" else "Update Class / Room",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ROUTINE_DAYS.forEach { (code, label) ->
                        val active = day.equals(code, true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF2563EB) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                                .clickable { day = code }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else ink
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = course,
                    onValueChange = { course = it },
                    label = { Text("Course Code / Name (e.g. CSE 301)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room (e.g. Room 2517)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = notifyStudents, onCheckedChange = { notifyStudents = it })
                    Text(
                        text = "Notify students about this schedule update",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        color = ink
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
                    }
                    Button(
                        onClick = { onSave(day, course, room, startTime, endTime, notifyStudents) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Text("Save", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
