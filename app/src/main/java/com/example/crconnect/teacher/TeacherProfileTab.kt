package com.example.crconnect.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.crconnect.BuildConfig
import com.example.crconnect.SessionManager
import com.example.crconnect.student.GlassCrBadge
import com.example.crconnect.student.LocalIsDarkTheme
import com.example.crconnect.student.PlusJakartaSansFontFamily

@Composable
fun TeacherProfileTab(
    uiState: TeacherPortalUiState,
    onPickProfilePhoto: () -> Unit,
    onSaveProfileDetails: (name: String, teacherId: String, department: String) -> Unit,
    onOpenManageSections: () -> Unit,
    onReleaseActiveSection: () -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenAuditLogs: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSignOut: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF131C31) else Color.White
    val cardBorder = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var isEditProfileOpen by remember { mutableStateOf(false) }
    var isReleaseConfirmOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. PROFILE HERO CARD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(26.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                TeacherAvatarCircle(
                    profileImageUrl = uiState.profile.profileImageUrl,
                    sizeDp = 86,
                    onClick = onPickProfilePhoto
                )
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = 2.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB))
                        .border(2.dp, cardBg, CircleShape)
                        .clickable { onPickProfilePhoto() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = uiState.profile.name,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ink
                )
                GlassCrBadge(label = "ADMIN")
            }

            Text(
                text = uiState.profile.department,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = mute
            )

            if (uiState.profile.email.isNotBlank()) {
                Text(
                    text = "${uiState.profile.email} · ID: ${uiState.profile.teacherId}",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF2563EB),
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = { isEditProfileOpen = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit Profile Details", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
            }
        }

        // 2. ASSIGNED SECTIONS & INTAKE WORKSPACE CARD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Assigned Teaching Workspace",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ink
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileInfoPill(
                    label = "Active Section",
                    value = uiState.profile.activeSection.ifBlank { "None" },
                    isDark = isDark,
                    ink = ink,
                    mute = mute,
                    modifier = Modifier.weight(1f)
                )
                ProfileInfoPill(
                    label = "All Sections",
                    value = uiState.profile.assignedSections.joinToString(", ").ifBlank { "None" },
                    isDark = isDark,
                    ink = ink,
                    mute = mute,
                    modifier = Modifier.weight(1f)
                )
                ProfileInfoPill(
                    label = "Intakes",
                    value = uiState.profile.assignedIntakes.ifBlank { "None" },
                    isDark = isDark,
                    ink = ink,
                    mute = mute,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenManageSections,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manage Sections", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                }

                if (uiState.profile.activeSection.isNotBlank()) {
                    OutlinedButton(
                        onClick = { isReleaseConfirmOpen = true },
                        modifier = Modifier.height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LinkOff, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Release", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                    }
                }
            }
        }

        // 3. APPEARANCE (ZERO-FLICKER THEME SWITCHER)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Appearance",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ink
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    Triple("Light", SessionManager.THEME_LIGHT, Icons.Default.LightMode),
                    Triple("Dark", SessionManager.THEME_DARK, Icons.Default.DarkMode),
                    Triple("System", SessionManager.THEME_SYSTEM, Icons.Default.BrightnessAuto)
                )
                modes.forEach { (label, mode, icon) ->
                    val active = uiState.themeMode.equals(mode, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Color(0xFF2563EB) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                            .clickable { onSelectThemeMode(mode) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = label, tint = if (active) Color.White else mute, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else ink
                        )
                    }
                }
            }
        }

        // 4. SECURITY, LOGS, UPDATES & LOGOUT
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ProfileSettingRow("Security & Biometric Lock", "Fingerprint gate & password reset", Icons.Default.Security, ink, mute, onOpenSecurity)
            ProfileSettingRow("Admin Activity Logs", "${uiState.auditLogs.size} recent section events", Icons.Default.History, ink, mute, onOpenAuditLogs)
            ProfileSettingRow("Check for App Updates", "Version ${BuildConfig.VERSION_NAME}", Icons.Default.SystemUpdate, ink, mute, onCheckUpdates)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(if (isDark) Color(0x22EF4444) else Color(0xFFFEF2F2))
                .border(1.dp, if (isDark) Color(0x44EF4444) else Color(0xFFFECACA), RoundedCornerShape(18.dp))
                .clickable { onSignOut() }
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sign Out of Teacher Portal",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF4444)
            )
        }

        Spacer(modifier = Modifier.height(90.dp))
    }

    if (isEditProfileOpen) {
        EditTeacherProfileDialog(
            initialName = uiState.profile.name,
            initialId = uiState.profile.teacherId,
            initialDept = uiState.profile.department,
            onDismiss = { isEditProfileOpen = false },
            onSave = { name, id, dept ->
                onSaveProfileDetails(name, id, dept)
                isEditProfileOpen = false
            }
        )
    }

    if (isReleaseConfirmOpen) {
        AlertDialog(
            onDismissRequest = { isReleaseConfirmOpen = false },
            title = {
                Text("Release Section ${uiState.profile.activeSection}?", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Section ${uiState.profile.activeSection} will be unlinked from your profile so another course advisor can claim it.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isReleaseConfirmOpen = false
                        onReleaseActiveSection()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Release Section", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isReleaseConfirmOpen = false }) {
                    Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoPill(
    label: String,
    value: String,
    isDark: Boolean,
    ink: Color,
    mute: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontFamily = PlusJakartaSansFontFamily, fontSize = 11.sp, color = mute)
        Text(text = value, fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
    }
}

@Composable
private fun ProfileSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    ink: Color,
    mute: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x1F2563EB)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontFamily = PlusJakartaSansFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink)
            Text(text = subtitle, fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp, color = mute)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = mute)
    }
}

@Composable
private fun EditTeacherProfileDialog(
    initialName: String,
    initialId: String,
    initialDept: String,
    onDismiss: () -> Unit,
    onSave: (name: String, teacherId: String, dept: String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var name by remember { mutableStateOf(initialName) }
    var teacherId by remember { mutableStateOf(initialId) }
    var dept by remember { mutableStateOf(initialDept) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) Color(0xFF111827) else Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Edit Teacher Profile", fontFamily = PlusJakartaSansFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = teacherId,
                    onValueChange = { teacherId = it },
                    label = { Text("Faculty / Teacher ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = dept,
                    onValueChange = { dept = it },
                    label = { Text("Department (e.g. Department of CSE, BUBT)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancel", fontFamily = PlusJakartaSansFontFamily)
                    }
                    Button(
                        onClick = { onSave(name, teacherId, dept) },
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
