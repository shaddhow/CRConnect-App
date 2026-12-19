package com.example.crconnect.teacher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crconnect.student.GlassCrBadge
import com.example.crconnect.student.LocalIsDarkTheme
import com.example.crconnect.student.PlusJakartaSansFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherStudentsTab(
    uiState: TeacherPortalUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (StudentDirectoryFilter) -> Unit,
    onRefreshStudents: () -> Unit,
    onOpenManageSections: () -> Unit,
    onToggleStudentCr: (TeacherStudentItem) -> Unit,
    onResetStudentVote: (TeacherStudentItem) -> Unit,
    onRemoveStudentFromSection: (TeacherStudentItem) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF131C31) else Color.White
    val cardBorder = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var selectedStudent by remember { mutableStateOf<TeacherStudentItem?>(null) }
    var studentPendingRemoval by remember { mutableStateOf<TeacherStudentItem?>(null) }

    val filteredStudents = remember(uiState.students, uiState.studentSearchQuery, uiState.studentFilter) {
        filterTeacherStudents(uiState.students, uiState.studentSearchQuery, uiState.studentFilter)
    }

    val crCount = remember(uiState.students) { uiState.students.count { it.isCr } }
    val votedCount = remember(uiState.students) { uiState.students.count { it.hasVoted } }
    val pendingCount = (uiState.students.size - votedCount).coerceAtLeast(0)

    val missingSectionOrIntake = uiState.profile.activeSection.isBlank() ||
        uiState.profile.assignedIntakes.isBlank() ||
        uiState.profile.assignedIntakes == "--"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Enrolled Students Directory",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink
                        )
                        Text(
                            text = "${sanitizeTeacherDepartment(uiState.profile.department)} · Sec ${uiState.profile.activeSection.ifBlank { "None" }} · Intake ${uiState.profile.assignedIntakes.ifBlank { "Not set" }}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = mute
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x1F2563EB))
                            .clickable { onRefreshStudents() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                    }
                }

                OutlinedTextField(
                    value = uiState.studentSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search name, ID, or email...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.studentSearchQuery.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                modifier = Modifier.clickable { onSearchQueryChange("") }
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val counts = mapOf(
                        StudentDirectoryFilter.ALL to uiState.students.size,
                        StudentDirectoryFilter.CR to crCount,
                        StudentDirectoryFilter.VOTED to votedCount,
                        StudentDirectoryFilter.PENDING to pendingCount
                    )
                    StudentDirectoryFilter.values().forEach { filter ->
                        val active = uiState.studentFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Color(0xFF2563EB)
                                    else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                                )
                                .clickable { onFilterChange(filter) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "${filter.label} (${counts[filter] ?: 0})",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else mute
                            )
                        }
                    }
                }
            }
        }

        if (missingSectionOrIntake) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardBg)
                        .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Section & Intake Required",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ink
                    )
                    Text(
                        text = "Assign your section and intake (e.g. Sec 6, Intake 55) to load enrolled students accurately.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        color = mute
                    )
                    Button(
                        onClick = onOpenManageSections,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Set Section & Intake", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        } else if (uiState.isLoadingStudents) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2563EB), strokeWidth = 3.dp)
                }
            }
        } else if (filteredStudents.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.students.isEmpty()) {
                            "No students registered for Sec ${uiState.profile.activeSection} (Intake ${uiState.profile.assignedIntakes}) yet."
                        } else {
                            "No students match your current search or filter."
                        },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = mute
                    )
                }
            }
        } else {
            items(filteredStudents, key = { "${it.uidKey}_${it.studentId}" }) { student ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardBg)
                        .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                        .clickable { selectedStudent = student }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TeacherAvatarCircle(profileImageUrl = student.profileImageUrl, sizeDp = 46)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = student.name,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (student.isCr) {
                                Spacer(modifier = Modifier.width(6.dp))
                                GlassCrBadge(label = "CR")
                            }
                        }
                        Text(
                            text = "ID: ${student.studentId} · Int ${student.intake.ifBlank { "--" }}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2563EB)
                        )
                        if (student.email.isNotBlank()) {
                            Text(
                                text = student.email,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                color = mute,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (student.hasVoted) Color(0x2210B981) else Color(0x1F94A3B8))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (student.hasVoted) "Voted" else "Pending",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (student.hasVoted) Color(0xFF10B981) else mute
                        )
                    }

                    Icon(Icons.Default.MoreVert, contentDescription = "Actions", tint = mute, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    selectedStudent?.let { student ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedStudent = null },
            sheetState = sheetState,
            containerColor = if (isDark) Color(0xFF0F172A) else Color.White,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TeacherAvatarCircle(profileImageUrl = student.profileImageUrl, sizeDp = 54)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = student.name,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ink
                            )
                            if (student.isCr) {
                                Spacer(modifier = Modifier.width(6.dp))
                                GlassCrBadge(label = "CR")
                            }
                        }
                        Text(
                            text = "ID: ${student.studentId} · Sec ${student.section} · Intake ${student.intake}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            color = Color(0xFF2563EB),
                            fontWeight = FontWeight.SemiBold
                        )
                        if (student.email.isNotBlank()) {
                            Text(
                                text = student.email,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = mute
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            copyToClipboard(context, "Student ID", student.studentId)
                            onShowToast("Copied Student ID")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy ID", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.5.sp)
                    }
                    if (student.email.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "Student Email", student.email)
                                onShowToast("Copied Email")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Email", fontFamily = PlusJakartaSansFontFamily, fontSize = 12.5.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        selectedStudent = null
                        onToggleStudentCr(student)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (student.isCr) Color(0xFFD97706) else Color(0xFF2563EB)
                    )
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (student.isCr) "Revoke Class Representative (CR)" else "Assign as Class Representative (CR)",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                if (student.hasVoted) {
                    OutlinedButton(
                        onClick = {
                            selectedStudent = null
                            onResetStudentVote(student)
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Single Election Vote", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedButton(
                    onClick = {
                        selectedStudent = null
                        studentPendingRemoval = student
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Remove from Section ${student.section}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    studentPendingRemoval?.let { st ->
        AlertDialog(
            onDismissRequest = { studentPendingRemoval = null },
            title = {
                Text("Remove ${st.name}?", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This unlinks ${st.name} (ID: ${st.studentId}) from Section ${st.section}. Their account will not be deleted.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        studentPendingRemoval = null
                        onRemoveStudentFromSection(st)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Remove", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { studentPendingRemoval = null }) {
                    Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}
