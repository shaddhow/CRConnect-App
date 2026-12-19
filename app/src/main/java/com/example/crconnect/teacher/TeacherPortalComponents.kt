package com.example.crconnect.teacher

import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.signature.ObjectKey
import com.example.crconnect.ProfileImageCacheHelper
import com.example.crconnect.SessionManager
import com.example.crconnect.core.utils.HapticUtils
import com.example.crconnect.student.AnimatedAvatarPlaceholder
import com.example.crconnect.student.GlassCrBadge
import com.example.crconnect.student.LocalIsDarkTheme
import com.example.crconnect.student.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class TeacherNavSlot(
    val label: String,
    val icon: ImageVector,
    val tabIndex: Int
)

@Composable
fun TeacherExpandableBottomNavigation(
    selectedTab: Int,
    isElectionLive: Boolean,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val navUnselectedColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val items = remember {
        listOf(
            TeacherNavSlot("Home", Icons.Default.Home, 0),
            TeacherNavSlot("Election", Icons.Default.HowToVote, 1),
            TeacherNavSlot("Students", Icons.Default.People, 2),
            TeacherNavSlot("Profile", Icons.Default.Person, 3)
        )
    }
    val safeSelected = selectedTab.coerceIn(0, items.lastIndex)

    val dockBgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xF218243D), Color(0xF70E1629)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFAFFFFFF), Color(0xF5F1F5F9)))
    }
    val dockBorderBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0x4794A3B8), Color(0x1A334155)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
    }
    val activePillBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF2563EB), Color(0xFF0066FF))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .shadow(
                    elevation = if (isDark) 18.dp else 14.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = if (isDark) Color(0x99000000) else Color(0x260F172A),
                    spotColor = if (isDark) Color(0x99000000) else Color(0x260F172A)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(dockBgBrush)
                .border(1.dp, dockBorderBrush, RoundedCornerShape(32.dp))
                .padding(6.dp)
        ) {
            val weights = computeExpandableNavWeights(
                tabCount = items.size,
                selectedTab = safeSelected,
                activeWeight = 1.72f,
                inactiveWeight = 1.0f
            )
            val totalWeight = weights.sum().coerceAtLeast(1f)
            val activeSlotWidth = maxWidth * (1.72f / totalWeight)
            val inactiveSlotWidth = maxWidth * (1.0f / totalWeight)

            val pillOffsetX by animateDpAsState(
                targetValue = inactiveSlotWidth * safeSelected,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 300f),
                label = "teacherDockSlidingPill"
            )

            Box(
                modifier = Modifier
                    .offset(x = pillOffsetX)
                    .width(activeSlotWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0x880066FF),
                        spotColor = Color(0x880066FF)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(activePillBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(26.dp))
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, slot ->
                    val selected = safeSelected == idx
                    val slotWidth by animateDpAsState(
                        targetValue = if (selected) activeSlotWidth else inactiveSlotWidth,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 300f),
                        label = "teacherSlotWidth_$idx"
                    )
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) Color.White else navUnselectedColor,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "teacherDockTint_$idx"
                    )
                    val contentScale by animateFloatAsState(
                        targetValue = if (selected) 1.02f else 0.95f,
                        animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f),
                        label = "teacherDockScale_$idx"
                    )

                    Box(
                        modifier = Modifier
                            .width(slotWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    HapticUtils.lightClick(view)
                                    onTabSelected(slot.tabIndex)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.graphicsLayer {
                                scaleX = contentScale
                                scaleY = contentScale
                            },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                Icon(
                                    imageVector = slot.icon,
                                    contentDescription = slot.label,
                                    tint = contentTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (idx == 1 && isElectionLive && !selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(tween(220)) + expandHorizontally(tween(240)),
                                exit = fadeOut(tween(140)) + shrinkHorizontally(tween(180))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = slot.label,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherSectionSwitcherStrip(
    assignedSections: List<String>,
    activeSection: String,
    assignedIntakes: String,
    onSelectSection: (String) -> Unit,
    onOpenManageSections: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val stripBg = if (isDark) Color(0xCC131C31) else Color(0xE6FFFFFF)
    val stripBorder = if (isDark) Color(0x3360A5FA) else Color(0xFFE2E8F0)
    val chipIdleBg = if (isDark) Color(0xFF1B2742) else Color(0xFFF1F5F9)
    val chipIdleText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(stripBg)
            .border(1.dp, stripBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (assignedSections.isEmpty()) {
                Text(
                    text = "No section assigned",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = chipIdleText,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            } else {
                assignedSections.forEach { sec ->
                    val isActive = sec.equals(activeSection, ignoreCase = true)
                    val bg by animateColorAsState(
                        targetValue = if (isActive) Color(0xFF2563EB) else chipIdleBg,
                        animationSpec = tween(240),
                        label = "secChipBg_$sec"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (isActive) Color.White else chipIdleText,
                        animationSpec = tween(240),
                        label = "secChipFg_$sec"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable {
                                if (!isActive) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    HapticUtils.lightClick(view)
                                    onSelectSection(sec)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sec $sec",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            maxLines = 1
                        )
                    }
                }
            }

            if (assignedIntakes.isNotBlank() && assignedIntakes != "--") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Color(0x2638BDF8) else Color(0xFFE0F2FE))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Int $assignedIntakes",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) Color(0x263B82F6) else Color(0xFFEFF6FF))
                .border(1.dp, if (isDark) Color(0x4460A5FA) else Color(0xFFBFDBFE), RoundedCornerShape(12.dp))
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    HapticUtils.lightClick(view)
                    onOpenManageSections()
                }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (assignedSections.isEmpty()) Icons.Default.Add else Icons.Default.Tune,
                contentDescription = "Manage sections",
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (assignedSections.isEmpty()) "Assign" else "Manage",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB)
            )
        }
    }
}

@Composable
fun TeacherAvatarCircle(
    profileImageUrl: String,
    sizeDp: Int = 56,
    onClick: (() -> Unit)? = null
) {
    val boxMod = Modifier
        .size(sizeDp.dp)
        .clip(CircleShape)
        .let { if (onClick != null) it.clickable { onClick() } else it }

    Box(modifier = boxMod, contentAlignment = Alignment.Center) {
        val imgVersion = ProfileImageCacheHelper.cacheVersion
        key(profileImageUrl, imgVersion) {
            val bitmap = remember(profileImageUrl, imgVersion) {
                ProfileImageCacheHelper.loadBitmapFromPathOrBase64(profileImageUrl)
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Teacher Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else if (profileImageUrl.isNotBlank()) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(this)
                                .load(profileImageUrl)
                                .circleCrop()
                                .signature(ObjectKey("${profileImageUrl}_$imgVersion"))
                                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                                .into(this)
                        }
                    },
                    update = { v ->
                        Glide.with(v)
                            .load(profileImageUrl)
                            .circleCrop()
                            .signature(ObjectKey("${profileImageUrl}_$imgVersion"))
                            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                            .into(v)
                    },
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
                AnimatedAvatarPlaceholder(size = sizeDp.dp, iconSize = (sizeDp / 2).dp)
            }
        }
    }
}

@Composable
fun TeacherPortalDrawerContent(
    profile: TeacherProfileModel,
    selectedTab: Int,
    isElectionLive: Boolean,
    currentThemeMode: String,
    onSelectTab: (Int) -> Unit,
    onExportPdf: () -> Unit,
    onOpenAuditLogs: () -> Unit,
    onOpenSecurity: () -> Unit,
    onThemeModeSelected: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var isThemeExpanded by remember { mutableStateOf(false) }
    val chevronRot by animateFloatAsState(if (isThemeExpanded) 180f else 0f, label = "themeChevron")

    val drawerBg = if (isDark) Color(0xFF0B1120) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF131C31) else Color.White
    val borderCol = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Column(
        modifier = Modifier
            .width(305.dp)
            .fillMaxHeight()
            .background(drawerBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                .clickable { onSelectTab(3) }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeacherAvatarCircle(profileImageUrl = profile.profileImageUrl, sizeDp = 50)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.name,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassCrBadge(label = "ADMIN")
                }
                Text(
                    text = profile.department,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = mute,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val secInfo = if (profile.activeSection.isNotBlank()) "Active: Sec ${profile.activeSection}" else "No section selected"
                Text(
                    text = secInfo,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF3B82F6)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        DrawerNavRow("Classroom Hub", Icons.Default.Home, selectedTab == 0, ink, mute) { onSelectTab(0) }
        DrawerNavRow(
            label = if (isElectionLive) "Election Console (LIVE)" else "Election Console",
            icon = Icons.Default.HowToVote,
            active = selectedTab == 1,
            ink = ink,
            mute = mute
        ) { onSelectTab(1) }
        DrawerNavRow("Student Directory & CR", Icons.Default.People, selectedTab == 2, ink, mute) { onSelectTab(2) }
        DrawerNavRow("Export Election PDF", Icons.Default.PictureAsPdf, false, ink, mute) { onExportPdf() }
        DrawerNavRow("Admin Activity Logs", Icons.Default.History, false, ink, mute) { onOpenAuditLogs() }
        DrawerNavRow("Security & Biometric", Icons.Default.Security, false, ink, mute) { onOpenSecurity() }

        // Expandable Zero-Flicker Theme Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isThemeExpanded = !isThemeExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.BrightnessAuto, contentDescription = null, tint = mute, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Appearance",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ink
                    )
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = mute,
                    modifier = Modifier.rotate(chevronRot)
                )
            }

            AnimatedVisibility(visible = isThemeExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modes = listOf(
                        Triple("Light", SessionManager.THEME_LIGHT, Icons.Default.LightMode),
                        Triple("Dark", SessionManager.THEME_DARK, Icons.Default.DarkMode),
                        Triple("Auto", SessionManager.THEME_SYSTEM, Icons.Default.BrightnessAuto)
                    )
                    modes.forEach { (title, mode, ic) ->
                        val active = currentThemeMode.equals(mode, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF2563EB) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                                .clickable { onThemeModeSelected(mode) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = ic,
                                contentDescription = title,
                                tint = if (active) Color.White else mute,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else ink
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color(0x22EF4444) else Color(0xFFFEF2F2))
                .border(1.dp, if (isDark) Color(0x44EF4444) else Color(0xFFFECACA), RoundedCornerShape(16.dp))
                .clickable { onSignOut() }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign Out",
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Sign Out",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF4444)
            )
        }
    }
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    active: Boolean,
    ink: Color,
    mute: Color,
    onClick: () -> Unit
) {
    val bg = if (active) Color(0x1F2563EB) else Color.Transparent
    val fg = if (active) Color(0xFF2563EB) else ink
    val icColor = if (active) Color(0xFF2563EB) else mute

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = icColor, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 14.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ManageTeacherSectionsDialog(
    initialSections: List<String>,
    initialIntakes: String,
    onDismiss: () -> Unit,
    onSave: (sectionsCsv: String, intakesCsv: String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var sectionsInput by remember { mutableStateOf(initialSections.joinToString(", ")) }
    var intakesInput by remember { mutableStateOf(initialIntakes) }
    val surfaceBg = if (isDark) Color(0xFF111827) else Color.White
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp)),
            color = surfaceBg,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Assigned Sections & Intakes",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink
                )
                Text(
                    text = "Separate multiple sections or intakes with commas (e.g., Sections: 6, 7 · Intake: 55).",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    color = mute
                )

                OutlinedTextField(
                    value = sectionsInput,
                    onValueChange = { sectionsInput = it },
                    label = { Text("Assigned Sections (e.g. 6, 7)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = intakesInput,
                    onValueChange = { intakesInput = it },
                    label = { Text("Assigned Intakes (e.g. 55)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onSave(sectionsInput, intakesInput) },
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

@Composable
fun TeacherAuditLogDialog(
    logs: List<TeacherAuditLogItem>,
    activeSection: String,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val surfaceBg = if (isDark) Color(0xFF111827) else Color.White
    val rowBg = if (isDark) Color(0xFF1A2438) else Color(0xFFF8FAFC)
    val ink = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mute = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 520.dp),
            color = surfaceBg,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin Activity Logs",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink
                        )
                        Text(
                            text = if (activeSection.isNotBlank()) "Section $activeSection audit trail" else "Recent teacher actions",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = mute
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(rowBg)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = mute, modifier = Modifier.size(18.dp))
                    }
                }

                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No activity logs recorded for this section yet.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            color = mute
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(logs, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rowBg)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = item.action,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ink
                                )
                                val timeStr = if (item.timestamp > 0L) fmt.format(Date(item.timestamp)) else "Just now"
                                Text(
                                    text = "${item.adminName} · $timeStr",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    color = mute
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
