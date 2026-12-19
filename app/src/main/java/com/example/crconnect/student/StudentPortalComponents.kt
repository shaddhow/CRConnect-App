package com.example.crconnect.student

import android.graphics.BitmapFactory
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.signature.ObjectKey
import com.example.crconnect.ProfileImageCacheHelper
import java.io.File
import androidx.compose.runtime.key
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crconnect.R
import com.example.crconnect.SessionManager
import com.example.crconnect.core.utils.HapticUtils

@Composable
fun DesignCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(padding)
        ) {
            content()
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val contentColor = if (enabled) Color.White else DisabledText
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = Color(0x660066FF),
                        spotColor = Color(0x660066FF)
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Primary,
            contentColor = Color.White,
            disabledContainerColor = if (LocalIsDarkTheme.current) Color(0xFF1E293B) else DisabledBg,
            disabledContentColor = if (LocalIsDarkTheme.current) Color(0xFF64748B) else DisabledText
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
                color = contentColor
            )
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    isDanger: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val contentColor = when {
        !enabled -> if (isDark) Color(0xFF64748B) else DisabledText
        isDanger -> if (isDark) Color(0xFFF87171) else ErrorColor
        else -> if (isDark) Color(0xFF60A5FA) else Primary
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isDanger) {
                if (isDark) Color(0x1FEF4444) else DangerTint
            } else MaterialTheme.colorScheme.surface,
            contentColor = contentColor,
            disabledContainerColor = if (isDark) Color(0xFF1E293B) else DisabledBg,
            disabledContentColor = if (isDark) Color(0xFF64748B) else DisabledText
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                !enabled -> if (isDark) Color(0xFF334155) else DisabledBg
                isDanger -> if (isDark) Color(0x44EF4444) else DangerBorder
                else -> if (isDark) Color(0xFF60A5FA) else Primary
            }
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
                color = contentColor
            )
        }
    }
}

@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Primary
) {
    Text(
        text = text,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) color else DisabledText,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Composable
fun TopHeader(
    title: String = "Class Routine",
    name: String = "Student",
    department: String = "",
    initials: String = "ST",
    profileImageUrl: String = "",
    isCr: Boolean = false,
    isProfileTab: Boolean = false,
    profileTabTitle: String = "Student Profile",
    roleBadgeLabel: String? = null,
    unreadNotificationCount: Int = 0,
    onMenuClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = title.ifBlank { "Class Routine" }
    val displayDepartment = if (department.isNotBlank()) {
        if (department.contains("CSE", ignoreCase = true) && !department.contains("BUBT", ignoreCase = true)) {
            "Dept. of CSE, BUBT"
        } else {
            department
        }
    } else {
        "Dept. of CSE, BUBT"
    }
    val displayInitials = if (initials.isNotBlank()) initials else computeInitials(name.ifBlank { "Student" })
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val glassCircleBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xE618243D), Color(0xF010182B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9)))
    }
    val glassCircleBorder = if (isDark) {
        Brush.verticalGradient(listOf(Color(0x4794A3B8), Color(0x1A334155)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Frosted Circular Menu Button (matches Bell & Dock glass language)
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(glassCircleBg)
                .border(1.dp, glassCircleBorder, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    HapticUtils.lightClick(view)
                    onMenuClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Box(
                    modifier = Modifier
                        .width(17.dp)
                        .height(2.2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface)
                )
                Box(
                    modifier = Modifier
                        .width(11.dp)
                        .height(2.2.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        if (!isProfileTab) {
            // 2. Avatar Circle: 44dp x 44dp, filled #0066FF
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onAvatarClick() },
                contentAlignment = Alignment.Center
            ) {
                val imgVersion = ProfileImageCacheHelper.cacheVersion
                key(profileImageUrl, imgVersion) {
                    val bitmap = remember(profileImageUrl, imgVersion) {
                        ProfileImageCacheHelper.loadBitmapFromPathOrBase64(profileImageUrl)
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else if (profileImageUrl.isNotBlank()) {
                        AndroidView(
                            factory = { ctx ->
                                ImageView(ctx).apply {
                                    layoutParams = android.view.ViewGroup.LayoutParams(
                                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    Glide.with(this)
                                        .load(profileImageUrl)
                                        .circleCrop()
                                        .signature(ObjectKey("${profileImageUrl}_$imgVersion"))
                                        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                                        .into(this)
                                }
                            },
                            update = { view ->
                                Glide.with(view)
                                    .load(profileImageUrl)
                                    .circleCrop()
                                    .signature(ObjectKey("${profileImageUrl}_$imgVersion"))
                                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                                    .into(view)
                            },
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        AnimatedAvatarPlaceholder(size = 40.dp, iconSize = 20.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))
        }

        // 3. Title & Subtitle Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            if (isProfileTab) {
                // When Profile tab is active: Show balanced screen title & university department subtitle
                Text(
                    text = profileTabTitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = displayDepartment,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                val rawHeaderName = name.ifBlank { displayTitle }.trim()
                val formattedHeaderName = remember(rawHeaderName) {
                    val cleaned = rawHeaderName.replace(Regex("\\s*-\\s*"), "-")
                    if (cleaned == cleaned.uppercase(java.util.Locale.ROOT) && cleaned.any { it.isLetter() }) {
                        cleaned.lowercase(java.util.Locale.ROOT).split(" ").joinToString(" ") { word ->
                            word.split("-").joinToString("-") { part ->
                                part.replaceFirstChar { ch ->
                                    if (ch.isLowerCase()) ch.titlecase(java.util.Locale.ROOT) else ch.toString()
                                }
                            }
                        }
                    } else {
                        cleaned
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formattedHeaderName,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val badgeText = roleBadgeLabel?.takeIf { it.isNotBlank() } ?: if (isCr) "CR" else null
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        GlassCrBadge(label = badgeText)
                    }
                }
                Text(
                    text = displayDepartment,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // 4. Frosted Circular Notification Bell Button (1-tap access across all tabs)
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(glassCircleBg)
                .border(1.dp, glassCircleBorder, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    HapticUtils.lightClick(view)
                    onNotificationsClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = if (unreadNotificationCount > 0) {
                    if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(20.dp)
            )
            if (unreadNotificationCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .size(if (unreadNotificationCount > 9) 17.dp else 15.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StudentBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val navUnselectedColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val items = remember {
        listOf(
            Triple("Routine", R.drawable.ic_nav_routine, 0),
            Triple("Academics", R.drawable.ic_nav_attendance, 1),
            Triple("Profile", R.drawable.ic_nav_profile, 3)
        )
    }
    val activeSlotIndex = items.indexOfFirst { it.third == selectedTab }.coerceAtLeast(0)

    val dockBgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xF218243D), Color(0xF70E1629))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFAFFFFFF), Color(0xF5F1F5F9))
        )
    }

    val dockBorderBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0x4794A3B8), Color(0x1A334155))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
        )
    }

    val activePillBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF2563EB), Color(0xFF0066FF))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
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
                .border(
                    width = 1.dp,
                    brush = dockBorderBrush,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(6.dp)
        ) {
            val slotWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * activeSlotIndex,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = 420f
                ),
                label = "dockSlidingPillOffset"
            )

            // Single continuous GPU-smooth sliding blue pill (zero layout reflow)
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0x880066FF),
                        spotColor = Color(0x880066FF)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(activePillBrush)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(26.dp)
                    )
            )

            // Fixed equal-width tab slots (no jumping or reflow)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (label, iconRes, index) ->
                    val selected = selectedTab == index
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) Color.White else navUnselectedColor,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                        label = "dockTint_$index"
                    )
                    val contentScale by animateFloatAsState(
                        targetValue = if (selected) 1.03f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = 420f
                        ),
                        label = "dockScale_$index"
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    HapticUtils.lightClick(view)
                                    onTabSelected(index)
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.graphicsLayer {
                                scaleX = contentScale
                                scaleY = contentScale
                            },
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (index == 1) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = label,
                                    tint = contentTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = label,
                                    tint = contentTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentTint,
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

@Composable
fun GlassCrBadge(
    modifier: Modifier = Modifier,
    label: String = "CR"
) {
    val isDark = LocalIsDarkTheme.current
    val badgeBg = if (isDark) Color(0xFF381500) else Color(0xFFFEF3C7)
    val badgeBorder = if (isDark) Color(0xFF92400E).copy(alpha = 0.5f) else Color(0xFFFDE68A)
    val badgeText = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(badgeBg)
            .border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = badgeText
        )
    }
}

@Composable
fun AnimatedAvatarPlaceholder(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AvatarPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .alpha(alpha)
            .clip(CircleShape)
            .background(Color(0xFF0066FF)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Profile",
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassySmoothSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkedTrackColor: Color = Color(0xFF0066FF),
    uncheckedTrackColor: Color = if (LocalIsDarkTheme.current) Color(0xFF24334B) else Color(0xFFCBD5E1),
    thumbColor: Color = Color.White
) {
    val haptic = LocalHapticFeedback.current
    val trackWidth = 44.dp
    val trackHeight = 24.dp
    val thumbSize = 18.dp
    val thumbPadding = 3.dp

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - thumbPadding else thumbPadding,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "thumbOffset"
    )

    val animatedTrackColor by animateColorAsState(
        targetValue = if (checked) checkedTrackColor else uncheckedTrackColor,
        animationSpec = tween(durationMillis = 250),
        label = "trackColor"
    )

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(animatedTrackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}


