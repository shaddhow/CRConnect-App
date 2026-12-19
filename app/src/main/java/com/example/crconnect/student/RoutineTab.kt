package com.example.crconnect.student

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.Star
import com.example.crconnect.R
import com.example.crconnect.RoutineCameraActivity
import com.example.crconnect.core.utils.HapticUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RoutineTab(
    uiState: StudentPortalUiState,
    onDaySelected: (Int) -> Unit,
    onOpenAddClass: () -> Unit,
    onCloseAddClass: () -> Unit,
    onAddClass: (courseName: String, timeSlot: String, room: String, colorIndex: Int, reminderMinutes: Int?, reminderNote: String, classType: String, meetingLink: String) -> Unit,
    onOpenEditClass: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onUpdateClass: (originalClass: ClassModel, courseName: String, timeSlot: String, room: String, targetDayIndex: Int, colorIndex: Int, isReschedule: Boolean, reminderMinutes: Int?, reminderNote: String, classType: String, meetingLink: String) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onDeleteSingleClass: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onRevertClass: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onToggleCancelClassToday: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onDuplicateClassToDay: (classModel: ClassModel, targetDayIndex: Int) -> Unit = { _, _ -> },
    onOpenNoticeSheet: () -> Unit = {},
    onDeleteRoutine: () -> Unit = {},
    onScannedEntriesAdded: (List<ClassEntry>) -> Unit = { _ -> },
    onLoadSampleRoutine: () -> Unit = {},
    onNavigateWeek: (Int) -> Unit = {},
    onToggleAttendance: (classId: String, targetState: String, dayIndex: Int) -> Unit = { _, _, _ -> },
    onOpenElection: () -> Unit = {},
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val isDark = LocalIsDarkTheme.current
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    val selectedDay = uiState.scheduleDays.find { it.dayIndex == uiState.selectedDayIndex }
        ?: uiState.scheduleDays.last()
    val classesForSelectedDay = (uiState.classMap[uiState.selectedDayIndex] ?: emptyList())
        .sortedBy { startMinutes(it.timeSlot) }

    val isOverallRoutineEmpty = remember(uiState.classMap) {
        uiState.classMap.isEmpty() || uiState.classMap.values.all { it.isEmpty() }
    }

    var isOcrLoading by remember { mutableStateOf(false) }

    // Real-time ticker: updates every 10 seconds so greeting & up next info recalculate live
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    val cal = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }

    val greetingTheme = remember(cal, uiState.profile.name) {
        getDynamicGreetingTheme(cal, uiState.profile.name)
    }

    val greetingSubtitle = remember(cal, uiState.classMap) {
        getDynamicGreetingSubtitle(cal, uiState)
    }

    val upNextInfo = remember(currentTimeMillis, uiState.classMap, uiState.selectedDayIndex, uiState.currentWeekOffset) {
        getUpNextClassInfo(uiState, currentTimeMillis)
    }

    fun processSelectedImage(uri: Uri) {
        onCloseAddClass()
        isOcrLoading = true
        RoutineOcrParser.processOcrImage(
            context = context,
            imageUri = uri,
            onSuccess = { entries ->
                isOcrLoading = false
                if (entries.isNotEmpty()) {
                    onScannedEntriesAdded(entries)
                    onShowToast("Routine processed successfully! (${entries.size} classes found)")
                } else {
                    onShowToast("No classes detected in image. Please try a clearer photo.")
                }
            },
            onFailure = { e ->
                isOcrLoading = false
                onShowToast("Failed to process routine image: ${e.message}")
            }
        )
    }

    val cameraActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val capturedUriString = result.data?.getStringExtra(RoutineCameraActivity.EXTRA_CAPTURED_URI)
                ?: result.data?.dataString
            if (!capturedUriString.isNullOrEmpty()) {
                processSelectedImage(Uri.parse(capturedUriString))
            } else {
                val photoUri = result.data?.data
                if (photoUri != null) {
                    processSelectedImage(photoUri)
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val intent = Intent(context, RoutineCameraActivity::class.java)
            cameraActivityLauncher.launch(intent)
        } else {
            onShowToast("Camera permission is required to scan routine")
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            processSelectedImage(uri)
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            galleryPickerLauncher.launch("image/*")
        } else {
            galleryPickerLauncher.launch("image/*")
        }
    }

    val onScanCameraClick = {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(context, RoutineCameraActivity::class.java)
            cameraActivityLauncher.launch(intent)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val onChooseGalleryClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES)
            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                galleryPickerLauncher.launch("image/*")
            } else {
                storagePermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                galleryPickerLauncher.launch("image/*")
            } else {
                storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    val screenBg = Color.Transparent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. COMPACT GREETING ROW + ADD CLASS BUTTON
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Glassy Dynamic Time-of-Day Icon Badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (isDark) {
                                    listOf(greetingTheme.bgDarkStart, greetingTheme.bgDarkEnd)
                                } else {
                                    listOf(greetingTheme.bgLightStart, greetingTheme.bgLightEnd)
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = if (isDark) {
                                    listOf(greetingTheme.borderDarkStart, greetingTheme.borderDarkEnd)
                                } else {
                                    listOf(greetingTheme.borderLightStart, greetingTheme.borderLightEnd)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = greetingTheme.icon,
                        contentDescription = null,
                        tint = if (isDark) greetingTheme.iconTintDark else greetingTheme.iconTintLight,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Title & Subtitle (Clean Glassy Aesthetic, No cartoon emojis)
                Column(
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = greetingTheme.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = greetingSubtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Modern Quick Add (+) Glass Button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = if (isDark) Color(0x663B82F6) else Color(0x402563EB),
                        spotColor = if (isDark) Color(0x663B82F6) else Color(0x402563EB)
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0x4DFFFFFF),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onOpenAddClass() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add class",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 2. LIVE CR ELECTION BANNER (Clean Vector UI, displays only when teacher opens the election gate)
        if (uiState.isGateOpen) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        HapticUtils.lightClick(view)
                        onOpenElection()
                    },
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF1E1B4B).copy(alpha = 0.65f) else Color(0xFFEEF2FF),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isDark) Color(0xFF6366F1).copy(alpha = 0.35f) else Color(0xFFC7D2FE)
                ),
                shadowElevation = if (isDark) 0.dp else 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color(0xFF312E81) else Color(0xFFE0E7FF)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF4F46E5) else Color(0xFFC7D2FE),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HowToVote,
                            contentDescription = "Election Active",
                            tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CR Election Active",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFF8FAFC) else Color(0xFF1E1B4B)
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                        }
                        Text(
                            text = if (uiState.hasVoted) "Your ballot has been cast • Tap to view status" else "Voting gate is open • Tap to cast your ballot",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (isDark) Color(0xFF312E81) else Color.White,
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF4F46E5) else Color(0xFFE2E8F0)),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Enter Election",
                                tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. UNIFIED HERO CARD WITH LIVE PROGRESS RING (Exact A-to-Z HTML Spec)
        run {
            val selectedDayClasses = uiState.classMap[uiState.selectedDayIndex] ?: emptyList()
            val selectedDayClassCount = selectedDayClasses.size
            val classesCountText = "$selectedDayClassCount ${if (selectedDayClassCount == 1) "class" else "classes"}"
            val info = upNextInfo
            val hasTwoPages = info != null && info.isTodayCompleted && info.nextClassModel != null
            val isInspectionHero = LocalInspectionMode.current
            val activeHeroClass = info?.classModel ?: info?.nextClassModel
            val heroSavedColor = activeHeroClass?.let { cls ->
                cls.colorIndex ?: remember(cls.id, cls.courseName, isInspectionHero) {
                    if (isInspectionHero) null else RoutineRepository(context).getClassAccentColor(cls.id, cls.courseName)
                }
            }
            val heroVariant = when {
                heroSavedColor != null -> CardColorVariant.forPaletteIndex(heroSavedColor)
                info?.isHappeningNow == true -> CardColorVariant.GREEN
                activeHeroClass != null -> CardColorVariant.forCourse(activeHeroClass.courseName, isLive = false)
                else -> CardColorVariant.PURPLE
            }

            // Sync Hero gradient & glow with the class's selected Accent Color (Blue, Green, Amber, Purple, Rose, Cyan)
            val (targetH1, targetH2, targetGlow) = heroGradientForVariant(heroVariant)

            val heroH1 by animateColorAsState(
                targetValue = targetH1,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "heroGradH1"
            )
            val heroH2 by animateColorAsState(
                targetValue = targetH2,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "heroGradH2"
            )
            val heroGlow by animateColorAsState(
                targetValue = targetGlow,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "heroGradGlow"
            )

            // 2000ms pulse ripple animation matching CSS @keyframes p (expands 0->9dp radius by 70%, fades 0.7->0)
            val pulseTransition = rememberInfiniteTransition(label = "heroPulseRipple")
            val pulseProgress by pulseTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "heroPulseProgress"
            )
            val pulsePhase = (pulseProgress / 0.70f).coerceIn(0f, 1f)
            val pulseRingScale = 1f + (2.25f * pulsePhase) // 8dp -> 26dp (+9dp radius)
            val pulseRingAlpha = if (pulseProgress <= 0.70f) 0.70f * (1f - pulsePhase) else 0f

            @Composable
            fun UnifiedRingHeroCard(
                statusLabel: String,
                statusPill: String,
                isLive: Boolean,
                courseRaw: String?,
                fallbackTitle: String,
                timeLine: String,
                roomValue: String,
                classesLabel: String,
                liveProgress: Float?
            ) {
                val parsedCourseCode = courseRaw?.substringBefore("(")?.trim()?.ifBlank { courseRaw }
                val parsedFaculty = courseRaw
                    ?.takeIf { it.contains("(") && it.contains(")") }
                    ?.substringAfter("(")
                    ?.substringBefore(")")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() && !it.equals("TBA", ignoreCase = true) }

                val ringDisplay = computeHeroRingDisplay(
                    statusPill = statusPill,
                    statusLabel = statusLabel,
                    isLive = isLive,
                    liveProgress = liveProgress,
                    hasClass = parsedCourseCode != null
                )
                val animatedRingProgress by animateFloatAsState(
                    targetValue = ringDisplay.progress,
                    animationSpec = tween(450, easing = FastOutSlowInEasing),
                    label = "heroRingProgress"
                )

                val prettyStatus = remember(statusLabel) {
                    val trimmed = statusLabel.trim()
                    if (trimmed == trimmed.uppercase(Locale.ROOT) && trimmed.isNotEmpty()) {
                        trimmed.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
                    } else {
                        trimmed
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = heroGlow,
                            spotColor = heroGlow
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(heroH1, heroH2),
                                start = Offset(0f, 0f),
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                            )
                        )
                ) {
                    // Decorative top-right translucent circle (.hero::after: 200px, right -60px, top -60px)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 60.dp, y = (-60).dp)
                            .size(200.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        // Top Row (.hero-row): Left text + Right 84dp live progress ring
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                // Status with pulsing dot (.status + .pulse)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .graphicsLayer {
                                                    scaleX = pulseRingScale
                                                    scaleY = pulseRingScale
                                                    alpha = pulseRingAlpha
                                                }
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isLive) Color(0xFF4ADE80) else Color.White)
                                        )
                                    }
                                    Text(
                                        text = prettyStatus.ifBlank { "Nothing scheduled" },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.90f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Course code + faculty pill (.code)
                                if (parsedCourseCode != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = parsedCourseCode,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            letterSpacing = (-1.2).sp,
                                            lineHeight = 36.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (parsedFaculty != null) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.20f))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = parsedFaculty,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = fallbackTitle.ifBlank { "Day off" },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = (-1.0).sp,
                                        lineHeight = 34.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Time line (.time)
                                Text(
                                    text = timeLine.ifBlank { "Enjoy the break" },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Live Progress Ring (.ring: 84x84, 7dp round stroke)
                            Box(
                                modifier = Modifier.size(84.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokePx = 7.dp.toPx()
                                    val inset = strokePx / 2f
                                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.25f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                    )
                                    if (animatedRingProgress > 0f) {
                                        drawArc(
                                            color = Color.White,
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedRingProgress.coerceIn(0f, 1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = ringDisplay.topText,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        lineHeight = 16.sp,
                                        maxLines = 1
                                    )
                                    if (ringDisplay.subText.isNotBlank()) {
                                        Text(
                                            text = ringDisplay.subText,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.80f),
                                            lineHeight = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Footer Glass Pills (.foot: Room + Classes)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Room Pill
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Room",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1
                                )
                                Text(
                                    text = roomValue.ifBlank { "—" },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = (-0.3).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Classes Pill
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Classes",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1
                                )
                                Text(
                                    text = classesLabel,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (info == null) {
                UnifiedRingHeroCard(
                    statusLabel = "Nothing scheduled",
                    statusPill = "",
                    isLive = false,
                    courseRaw = null,
                    fallbackTitle = if (selectedDayClassCount > 0) "Open day" else "Day off",
                    timeLine = if (selectedDayClassCount > 0) "$classesCountText planned" else "Enjoy the break",
                    roomValue = "—",
                    classesLabel = classesCountText,
                    liveProgress = null
                )
            } else if (hasTwoPages) {
                val pagerState = rememberPagerState(pageCount = { 2 })
                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(pagerState, uiState.selectedDayIndex, uiState.classMap) {
                    delay(3500L)
                    if (pagerState.currentPage == 0) {
                        pagerState.animateScrollToPage(1)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        if (page == 0) {
                            UnifiedRingHeroCard(
                                statusLabel = info.statusLabel,
                                statusPill = info.statusPill,
                                isLive = false,
                                courseRaw = null,
                                fallbackTitle = info.displayTitle ?: "All classes completed!",
                                timeLine = info.displayTime ?: "${info.completedCount} classes done",
                                roomValue = info.roomBadgeValue,
                                classesLabel = classesCountText,
                                liveProgress = null
                            )
                        } else {
                            val targetClass = info.nextClassModel
                            UnifiedRingHeroCard(
                                statusLabel = info.nextStatusLabel,
                                statusPill = info.nextStatusPill,
                                isLive = false,
                                courseRaw = targetClass?.courseName,
                                fallbackTitle = "",
                                timeLine = targetClass?.timeSlot ?: "",
                                roomValue = if (targetClass != null) extractCleanRoomNumber(targetClass.room) else "—",
                                classesLabel = classesCountText,
                                liveProgress = null
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(2) { pageIndex ->
                            val isSelected = pagerState.currentPage == pageIndex
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (isSelected) 16.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) heroH2 else Color(0xFF64748B).copy(alpha = 0.4f))
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pageIndex)
                                        }
                                    }
                            )
                        }
                    }
                }
            } else {
                val targetClass = info.classModel
                val liveProg = if (info.isHappeningNow && targetClass != null) {
                    getClassLiveProgress(uiState.selectedDayIndex, targetClass.timeSlot)
                } else null
                UnifiedRingHeroCard(
                    statusLabel = info.statusLabel,
                    statusPill = info.statusPill,
                    isLive = info.isHappeningNow,
                    courseRaw = targetClass?.courseName,
                    fallbackTitle = info.displayTitle ?: "Day off",
                    timeLine = targetClass?.timeSlot ?: info.displayTime ?: "Enjoy the break",
                    roomValue = if (targetClass != null) extractCleanRoomNumber(targetClass.room) else "—",
                    classesLabel = classesCountText,
                    liveProgress = liveProg
                )
            }
        }
        // 4. CR CONTROL PANEL (Only for CR users)
        if (uiState.isCr) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0x33D97706),
                        spotColor = Color(0x33D97706)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF111827) else Color.White
                ),
                border = BorderStroke(1.dp, if (isDark) Color(0x1AFFFFFF) else Color(0x0F000000))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassCrBadge()
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CR Control Panel",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Sec " + uiState.profile.section,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = "As the official CR of Section ${uiState.profile.section}, you can broadcast urgent notices or extra class alerts to all classmates.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp
                    )

                    Button(
                        onClick = onOpenNoticeSheet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD97706),
                            contentColor = Color.White
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Broadcast Class Notice",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 5. WEEK STRIP CARD
        val todayDayIndex = remember {
            when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> 0
                Calendar.SUNDAY -> 1
                Calendar.MONDAY -> 2
                Calendar.TUESDAY -> 3
                Calendar.WEDNESDAY -> 4
                Calendar.THURSDAY -> 5
                Calendar.FRIDAY -> 6
                else -> 0
            }
        }
        val totalWeekClasses = remember(uiState.classMap) {
            uiState.classMap.values.sumOf { it.size }
        }
        val offDaysCount = remember(uiState.scheduleDays, uiState.classMap) {
            uiState.scheduleDays.count { (uiState.classMap[it.dayIndex]?.size ?: 0) == 0 }
        }
        val showTodayJump = uiState.currentWeekOffset != 0 || uiState.selectedDayIndex != todayDayIndex

        val weekSurface = if (isDark) Color(0xFF141A2E) else Color.White
        val weekLine = if (isDark) Color(0xFF222A45) else Color(0xFFE4E9F2)
        val weekInk = if (isDark) Color(0xFFEEF2FF) else Color(0xFF101828)
        val weekMute = if (isDark) Color(0xFF8B95B3) else Color(0xFF667085)
        val weekAccent = if (isDark) Color(0xFF5B8CFF) else Color(0xFF2563EB)
        val weekChipBg = if (isDark) Color(0xFF1B2547) else Color(0xFFEAF1FF)
        val weekChipInk = if (isDark) Color(0xFFA9C0FF) else Color(0xFF1D4ED8)
        val weekShadowColor = if (isDark) Color(0x73000000) else Color(0x1A1E3C78)
        val density = LocalDensity.current
        val dayDragStepPx = with(density) { 44.dp.toPx() }
        val latestScheduleDays by rememberUpdatedState(uiState.scheduleDays)
        val latestSelectedDayIndex by rememberUpdatedState(uiState.selectedDayIndex)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = weekShadowColor,
                    spotColor = weekShadowColor
                )
                .clip(RoundedCornerShape(28.dp))
                .background(weekSurface)
                .border(1.dp, weekLine, RoundedCornerShape(28.dp))
                .pointerInput(dayDragStepPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragOffsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            val days = latestScheduleDays
                            val currentSlot = days.indexOfFirst { it.dayIndex == latestSelectedDayIndex }
                            val (nextSlot, remaining) = consumeHorizontalDayDragStep(
                                accumulatedDragPx = dragOffsetX + dragAmount,
                                thresholdPx = dayDragStepPx,
                                currentSlotIndex = currentSlot,
                                slotCount = days.size
                            )
                            dragOffsetX = remaining
                            if (nextSlot != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                HapticUtils.lightClick(view)
                                onDaySelected(days[nextSlot].dayIndex)
                            }
                        },
                        onDragEnd = { dragOffsetX = 0f },
                        onDragCancel = { dragOffsetX = 0f }
                    )
                }
                .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 16.dp)
        ) {
            Column {
                // Header Row (.wk-head)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = uiState.weekLabel,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = weekInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(weekChipBg)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$totalWeekClasses",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = weekChipInk,
                                maxLines = 1
                            )
                        }
                    }

                    // Nav Buttons (.nav: optional Today + two 34x34 rounded-12 buttons)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showTodayJump) {
                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(weekChipBg)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        HapticUtils.lightClick(view)
                                        if (uiState.currentWeekOffset != 0) {
                                            onNavigateWeek(-uiState.currentWeekOffset)
                                        }
                                        onDaySelected(todayDayIndex)
                                    }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Today",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = weekChipInk
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, weekLine, RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    HapticUtils.lightClick(view)
                                    onNavigateWeek(-1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous week",
                                tint = weekInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, weekLine, RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    HapticUtils.lightClick(view)
                                    onNavigateWeek(1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next week",
                                tint = weekInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 7-Day Grid (.days: 7 equal cols, 4dp gap, continuous sliding pill + -2dp lift)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val slotCount = uiState.scheduleDays.size.coerceAtLeast(1)
                    val slotGap = 4.dp
                    val slotWidth = ((maxWidth - slotGap * (slotCount - 1)) / slotCount).coerceAtLeast(0.dp)
                    val selectedSlotIndex = uiState.scheduleDays
                        .indexOfFirst { it.dayIndex == uiState.selectedDayIndex }
                        .coerceAtLeast(0)
                    val targetPillOffset = computeDayStripPillOffsetDp(
                        totalWidthDp = maxWidth.value,
                        slotGapDp = slotGap.value,
                        slotCount = slotCount,
                        selectedSlotIndex = selectedSlotIndex
                    ).dp
                    val pillOffsetX by animateDpAsState(
                        targetValue = targetPillOffset,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = 220f
                        ),
                        label = "weekDaySlidingPillOffset"
                    )

                    if (uiState.scheduleDays.isNotEmpty()) {
                        Box(modifier = Modifier.matchParentSize()) {
                            Box(
                                modifier = Modifier
                                    .offset(x = pillOffsetX, y = (-2).dp)
                                    .width(slotWidth)
                                    .fillMaxHeight()
                                    .shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(18.dp),
                                        ambientColor = weekAccent.copy(alpha = 0.45f),
                                        spotColor = weekAccent.copy(alpha = 0.45f)
                                    )
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(weekAccent)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(slotGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.scheduleDays.forEach { day ->
                            val dayClasses = uiState.classMap[day.dayIndex] ?: emptyList()
                            val isSelected = day.dayIndex == uiState.selectedDayIndex
                            val isToday = uiState.currentWeekOffset == 0 && day.dayIndex == todayDayIndex
                            val hasClasses = dayClasses.isNotEmpty()
                            val dotCount = dayClasses.size.coerceAtMost(3)

                            val liftY by animateDpAsState(
                                targetValue = if (isSelected) (-2).dp else 0.dp,
                                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                                label = "dayLift_${day.dayIndex}"
                            )
                            val titleColor by animateColorAsState(
                                targetValue = if (isSelected) Color.White.copy(alpha = 0.85f) else weekMute,
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                label = "dayTitleColor_${day.dayIndex}"
                            )
                            val dateColor by animateColorAsState(
                                targetValue = when {
                                    isSelected -> Color.White
                                    hasClasses -> weekInk
                                    else -> weekMute
                                },
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                label = "dayDateColor_${day.dayIndex}"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isSelected) Color.White else weekAccent,
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                label = "dayDotColor_${day.dayIndex}"
                            )
                            val todayBorderAlpha by animateFloatAsState(
                                targetValue = if (isToday && !isSelected) 1f else 0f,
                                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                label = "todayBorder_${day.dayIndex}"
                            )
                            val titleShortName = remember(day.shortName) {
                                day.shortName.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .offset(y = liftY)
                                    .clip(RoundedCornerShape(18.dp))
                                    .then(
                                        if (todayBorderAlpha > 0.01f) {
                                            Modifier.border(
                                                1.5.dp,
                                                weekAccent.copy(alpha = todayBorderAlpha),
                                                RoundedCornerShape(18.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (!isSelected) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            HapticUtils.lightClick(view)
                                            onDaySelected(day.dayIndex)
                                        }
                                    }
                                    .padding(top = 10.dp, bottom = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = titleShortName,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = titleColor,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = day.dateNumber.toString(),
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = if (isSelected || hasClasses) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = dateColor,
                                        maxLines = 1
                                    )
                                    Row(
                                        modifier = Modifier.height(5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(dotCount) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dynamic Legend (.legend)
                val selectedDayModel = uiState.scheduleDays.firstOrNull { it.dayIndex == uiState.selectedDayIndex }
                val monthToken = remember(uiState.weekLabel) {
                    uiState.weekLabel.trim().substringAfterLast(" ", "")
                }
                val legendText = if (selectedDayModel != null) {
                    formatWeekDayLegend(
                        dayShortName = selectedDayModel.shortName,
                        dateNumber = selectedDayModel.dateNumber,
                        monthLabel = monthToken,
                        classCount = (uiState.classMap[selectedDayModel.dayIndex] ?: emptyList()).size
                    )
                } else {
                    ""
                }
                Crossfade(
                    targetState = legendText,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                    label = "weekDayLegendCrossfade"
                ) { animatedLegend ->
                    if (animatedLegend.isNotBlank()) {
                        Text(
                            text = animatedLegend,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = weekMute,
                            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 12.dp)
                        )
                    }
                }
            }
        }

        // 6 & 7. DIRECTIONAL ANIMATED DAY HEADER + TIMELINE CLASS CARDS LIST
        AnimatedContent(
            targetState = uiState.selectedDayIndex,
            transitionSpec = {
                val direction = resolveDaySwitchDirection(
                    scheduleDays = uiState.scheduleDays,
                    initialDayIndex = initialState,
                    targetDayIndex = targetState
                )
                (fadeIn(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) { fullWidth ->
                        direction * (fullWidth / 12)
                    }).togetherWith(
                    fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)) +
                        slideOutHorizontally(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) { fullWidth ->
                            -direction * (fullWidth / 16)
                        }
                ).using(SizeTransform(clip = false))
            },
            label = "RoutineSelectedDayContentTransition"
        ) { animatedDayIndex ->
            val sectionDay = uiState.scheduleDays.find { it.dayIndex == animatedDayIndex } ?: selectedDay
            val sectionClasses = remember(uiState.classMap, animatedDayIndex) {
                (uiState.classMap[animatedDayIndex] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 6. SECTION HEADER ROW
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${getDayFullName(sectionDay.shortName)} classes",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE8F0FE) else Color(0xFF1A2540)
                        )
                        Text(
                            text = formatTimeRangeForDay(sectionClasses),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            color = if (isDark) Color(0xFF6B7F9E) else Color(0xFF8898B0)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (sectionClasses.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0x1F3B82F6) else Color(0x140066FF))
                                    .border(1.dp, if (isDark) Color(0x3360A5FA) else Color(0x280066FF), CircleShape)
                                    .clickable {
                                        val dayFull = getDayFullName(sectionDay.shortName)
                                        val shareText = formatDayRoutineShareText(dayFull, sectionClasses)
                                        try {
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Share $dayFull Routine"))
                                        } catch (_: Exception) {
                                            onShowToast("Unable to share routine")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share day routine",
                                    tint = Color(0xFF3B82F6),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDark) Color(0x263B82F6) else Color(0x1A3B82F6))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (sectionClasses.isNotEmpty()) "${sectionClasses.size} ${if (sectionClasses.size == 1) "class" else "classes"}" else "No classes",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3B82F6)
                            )
                        }
                    }
                }

                // 7. TIMELINE CLASS CARDS LIST
                if (sectionClasses.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        sectionClasses.forEachIndexed { index, classModel ->
                            val isLive = getClassTimingStatus(animatedDayIndex, classModel.timeSlot) == ClassTimingStatus.LIVE_NOW
                            val isInspection = LocalInspectionMode.current
                            val savedColor = classModel.colorIndex ?: remember(classModel.id, classModel.courseName, isInspection) {
                                if (isInspection) null else RoutineRepository(context).getClassAccentColor(classModel.id, classModel.courseName)
                            }
                            val colorVariant = if (isLive) {
                                CardColorVariant.GREEN
                            } else if (savedColor != null) {
                                CardColorVariant.forPaletteIndex(savedColor)
                            } else {
                                CardColorVariant.forCourse(classModel.courseName, isLive = false)
                            }
                            val isLastItem = index == sectionClasses.size - 1

                            TimelineRowItem(
                                classModel = classModel,
                                dayIndex = animatedDayIndex,
                                colorVariant = colorVariant,
                                isLastItem = isLastItem,
                                currentTimeMillis = currentTimeMillis,
                                onAttendanceChanged = { target ->
                                    onToggleAttendance(classModel.id, target, animatedDayIndex)
                                },
                                onEditClick = {
                                    onOpenEditClass(classModel, animatedDayIndex)
                                }
                            )
                        }
                    }
                } else if (isOverallRoutineEmpty) {
                    // EMPTY STATE 2 — No routine at all (Onboarding)
                    RoutineOnboardingEmptyCard(
                        isDark = isDark,
                        onScanCamera = onScanCameraClick,
                        onChooseGallery = onChooseGalleryClick,
                        onAddManually = onOpenAddClass
                    )
                } else {
                    // EMPTY STATE 1 — Off-day with Next Active Day Preview
                    val nextPreview = remember(uiState.classMap, animatedDayIndex, uiState.scheduleDays) {
                        var result: Triple<Int, String, Pair<Int, ClassModel>>? = null
                        for (step in 1..6) {
                            val candidateIdx = (animatedDayIndex + step) % 7
                            val classes = (uiState.classMap[candidateIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }
                            if (classes.isNotEmpty()) {
                                val nextDayObj = uiState.scheduleDays.find { it.dayIndex == candidateIdx }
                                val dName = nextDayObj?.shortName?.let { getDayFullName(it) } ?: "Next Day"
                                result = Triple(candidateIdx, dName, Pair(classes.size, classes.first()))
                                break
                            }
                        }
                        result
                    }
                    val nextDayIdxFound = nextPreview?.first
                    val firstClass = nextPreview?.third?.second
                    val firstTime = firstClass?.timeSlot?.split("-", "–")?.firstOrNull()?.trim()
                    val firstCourse = firstClass?.courseName?.let {
                        if (it.contains("(")) it.substringBefore("(").trim() else it
                    }

                    RoutineDayEmptyCard(
                        isDark = isDark,
                        dayName = getDayFullName(sectionDay.shortName),
                        nextDayName = nextPreview?.second,
                        nextDayClassCount = nextPreview?.third?.first ?: 0,
                        nextDayFirstTime = firstTime,
                        nextDayFirstCourse = firstCourse,
                        onJumpToNextDay = nextDayIdxFound?.let { targetIdx ->
                            { onDaySelected(targetIdx) }
                        },
                        onAddClass = onOpenAddClass
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // 8. ADD CLASS BOTTOM SHEET
    if (uiState.isAddClassSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseAddClass,
            sheetState = sheetState,
            containerColor = if (isDark) Color(0xFF0A0E1A) else Color(0xFFF3F6FC),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isDark) Color(0x33FFFFFF) else Color(0x33000000))
                )
            }
        ) {
            AddClassBottomSheetContent(
                selectedDayName = getDayFullName(selectedDay.shortName),
                initialManualMode = uiState.isAddClassManualMode,
                scheduleDays = uiState.scheduleDays,
                selectedDayIndex = uiState.selectedDayIndex,
                onSelectDay = { dayIdx -> onDaySelected(dayIdx) },
                existingClasses = uiState.classMap.values.flatten(),
                classMap = uiState.classMap,
                editingClass = uiState.editingClass,
                onAddClass = onAddClass,
                onUpdateClass = onUpdateClass,
                onDeleteSingleClass = onDeleteSingleClass,
                onRevertClass = onRevertClass,
                onToggleCancelClassToday = onToggleCancelClassToday,
                onDuplicateClassToDay = onDuplicateClassToDay,
                onScanCamera = onScanCameraClick,
                onChooseGallery = onChooseGalleryClick,
                onDeleteRoutine = {
                    onDeleteRoutine()
                    onCloseAddClass()
                },
                onShowToast = onShowToast
            )
        }
    }

    // 9. OCR LOADING DIALOG
    if (isOcrLoading) {
        Dialog(onDismissRequest = { }) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isDark) Color(0xFF111827) else Color.White)
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF3B82F6),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Reading your routine...",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFE8F0FE) else Color(0xFF1A2540),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// DAY CELL ITEM
// ══════════════════════════════════════════════════════════════
@Composable
private fun DayCellItem(
    day: DayModel,
    dayClasses: List<ClassModel>,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val cellShape = RoundedCornerShape(22.dp)
    val bgModifier = when {
        isSelected -> Modifier
            .shadow(
                elevation = if (isDark) 8.dp else 10.dp,
                shape = cellShape,
                ambientColor = Color(0x660066FF),
                spotColor = Color(0x660066FF)
            )
            .clip(cellShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2563EB), Color(0xFF0066FF))
                )
            )
        isToday -> Modifier
            .clip(cellShape)
            .border(1.2.dp, if (isDark) Color(0x8860A5FA) else Color(0x660066FF), cellShape)
        else -> Modifier
            .clip(cellShape)
    }

    val dayNameColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White.copy(alpha = 0.85f)
            isToday -> if (isDark) Color(0xFF93C5FD) else Color(0xFF0066FF)
            isDark -> Color(0xFF6B7F9E)
            else -> Color(0xFF94A3B8)
        },
        label = "dayNameColor"
    )

    val dayNumColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White
            isToday -> if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF)
            dayClasses.isNotEmpty() -> if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
            isDark -> Color(0xFF64748B)
            else -> Color(0xFF94A3B8)
        },
        label = "dayNumColor"
    )

    Box(
        modifier = modifier
            .then(bgModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticUtils.lightClick(view)
                onClick()
            }
            .padding(vertical = 8.dp, horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = day.shortName,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = dayNameColor,
                letterSpacing = 0.2.sp
            )

            Text(
                text = day.dateNumber.toString(),
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = dayNumColor,
                lineHeight = 18.sp
            )

            // Proportional Mini Workload Bar (unique visual indicator)
            if (dayClasses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White.copy(alpha = 0.45f)
                            else if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        )
                )
            } else {
                val barWidth = when {
                    dayClasses.size >= 3 -> 22.dp
                    dayClasses.size == 2 -> 15.dp
                    else -> 9.dp
                }
                val hasMissed = dayClasses.any { it.attendanceState == "missed" }
                val allAttended = dayClasses.all { it.attendanceState == "attended" }
                val barColor = when {
                    allAttended -> if (isSelected) Color(0xFF86EFAC) else Color(0xFF10B981)
                    hasMissed -> if (isSelected) Color(0xFFFCA5A5) else Color(0xFFEF4444)
                    isSelected -> Color.White.copy(alpha = 0.92f)
                    isDark -> Color(0xFF60A5FA)
                    else -> Color(0xFF0066FF)
                }
                Box(
                    modifier = Modifier
                        .width(barWidth)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// TIMELINE ROW ITEM
// ══════════════════════════════════════════════════════════════
@Composable
private fun TimelineRowItem(
    classModel: ClassModel,
    dayIndex: Int,
    colorVariant: CardColorVariant,
    isLastItem: Boolean,
    currentTimeMillis: Long = 0L,
    onAttendanceChanged: (String) -> Unit,
    onEditClick: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val timeRange = parseClassTimeRange(classModel.timeSlot)
    val timingStatus = getClassTimingStatus(dayIndex, classModel.timeSlot)
    val effectiveState = getEffectiveAttendanceState(dayIndex, classModel)
    val liveProgress = getClassLiveProgress(dayIndex, classModel.timeSlot)
    val animatedProgress by animateFloatAsState(
        targetValue = liveProgress,
        animationSpec = tween(600),
        label = "live_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Time Column (Start Time + Ends Label + End Time)
        Column(
            modifier = Modifier
                .width(54.dp)
                .fillMaxHeight()
                .padding(top = 14.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Start Time
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = timeRange.startHour,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFE8F0FE) else Color(0xFF1A2540),
                    lineHeight = 16.sp
                )
                Text(
                    text = timeRange.startAmPm,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFF6B7F9E) else Color(0xFF8898B0)
                )
            }

            // End Time
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "ends",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFF4A5D78) else Color(0xFFA0AEC0)
                )
                Text(
                    text = timeRange.endHour,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFF8898B0) else Color(0xFF64748B),
                    lineHeight = 14.sp
                )
                Text(
                    text = timeRange.endAmPm,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFF4A5D78) else Color(0xFFA0AEC0)
                )
            }
        }

        // 2. Timeline Line & Dots
        Column(
            modifier = Modifier
                .padding(top = 16.dp, bottom = 16.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status Dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .shadow(4.dp, CircleShape, ambientColor = colorVariant.dotColor, spotColor = colorVariant.dotColor)
                    .clip(CircleShape)
                    .background(colorVariant.dotColor)
            )

            // Dynamic Segment Line
            Box(
                modifier = Modifier
                    .padding(vertical = 3.dp)
                    .width(2.dp)
                    .weight(1f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        brush = if (isLastItem) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    colorVariant.segmentColor,
                                    colorVariant.segmentColor.copy(alpha = 0.15f)
                                )
                            )
                        } else {
                            SolidColor(colorVariant.segmentColor)
                        }
                    )
            )

            // End Dot (aligned with End Time)
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                    .border(
                        1.dp,
                        colorVariant.dotColor.copy(alpha = 0.5f),
                        CircleShape
                    )
            )
        }

        // 3. Class Card (Crisp Elevated White on Sky Canvas in Light Mode)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
                .shadow(
                    elevation = if (isDark) 6.dp else 6.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = if (isDark) Color(0x55000000) else Color(0x180284C7),
                    spotColor = if (isDark) Color(0x55000000) else Color(0x140F172A)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isDark) colorVariant.cardBgDark else Color.White
                )
                .border(
                    width = 1.dp,
                    color = if (isDark) colorVariant.borderDark else Color(0xFFD9E9F9),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                // Left Dynamic Accent / Live Progress Bar
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                        .background(
                            if (timingStatus == ClassTimingStatus.LIVE_NOW) {
                                colorVariant.gradientColors.first().copy(alpha = if (isDark) 0.22f else 0.15f)
                            } else if (timingStatus == ClassTimingStatus.PAST) {
                                colorVariant.gradientColors.first().copy(alpha = 0.35f)
                            } else {
                                Color.Transparent
                            }
                        )
                ) {
                    if (timingStatus == ClassTimingStatus.LIVE_NOW) {
                        val currentProgress = animatedProgress.coerceIn(0.06f, 1.0f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(currentProgress)
                                .clip(RoundedCornerShape(topStart = 18.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF22C55E),
                                            Color(0xFF10B981),
                                            Color(0xFF06B6D4)
                                        )
                                    )
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Color.White.copy(alpha = pulseAlpha))
                            )
                        }
                    } else if (timingStatus == ClassTimingStatus.PAST) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            colorVariant.gradientColors.first().copy(alpha = 0.5f),
                                            colorVariant.gradientColors.last().copy(alpha = 0.3f)
                                        )
                                    )
                                )
                        )
                    } else {
                        // Future: classic vibrant accent stripe
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(colorVariant.gradientColors)
                                )
                        )
                    }
                }

                // Card Main Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Live Happening Now Banner
                    if (timingStatus == ClassTimingStatus.LIVE_NOW) {
                        val remainingMins = getClassRemainingMinutes(classModel.timeSlot)
                        val pct = (animatedProgress * 100).toInt().coerceIn(1, 100)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDark) Color(0x2622C55E) else Color(0x1A22C55E))
                                .border(1.dp, Color(0x5922C55E), RoundedCornerShape(20.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                            )
                            Text(
                                text = "HAPPENING NOW · ${remainingMins}m left ($pct%)",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
                            )
                        }
                    }

                    // Course Name & Faculty Badge
                    val courseName = classModel.courseName
                    val hasFaculty = courseName.contains("(") && courseName.contains(")")
                    val codePart = if (hasFaculty) courseName.substringBefore("(").trim() else courseName
                    val facultyPart = if (hasFaculty) courseName.substringAfter("(").substringBefore(")").trim() else ""

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = codePart,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (classModel.isCancelledToday) {
                                    if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
                                } else if (isDark) Color(0xFFE8F0FE) else Color(0xFF1A2540),
                                textDecoration = if (classModel.isCancelledToday) {
                                    androidx.compose.ui.text.style.TextDecoration.LineThrough
                                } else null,
                                lineHeight = 22.sp
                            )
                            if (facultyPart.isNotBlank()) {
                                val badgeColor = colorVariant.dotColor
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(badgeColor.copy(alpha = if (isDark) 0.20f else 0.12f))
                                        .border(1.dp, badgeColor.copy(alpha = if (isDark) 0.38f else 0.24f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = facultyPart,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) badgeColor else colorVariant.heroAccentColor
                                    )
                                }
                            }
                            if (classModel.classType.equals("Lab", ignoreCase = true) || classModel.classType.equals("Online", ignoreCase = true)) {
                                val isOnline = classModel.classType.equals("Online", ignoreCase = true)
                                val typeColor = if (isOnline) Color(0xFF0284C7) else Color(0xFF7C3AED)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(typeColor.copy(alpha = if (isDark) 0.22f else 0.12f))
                                        .border(1.dp, typeColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = classModel.classType,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) typeColor.copy(alpha = 0.95f) else typeColor
                                    )
                                }
                            }
                            if (classModel.isCancelledToday) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isDark) Color(0x26EF4444) else Color(0x18DC2626))
                                        .border(1.dp, if (isDark) Color(0x44EF4444) else Color(0x33DC2626), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = "Cancelled",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                                    )
                                }
                            }
                            if (classModel.isRescheduled) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isDark) Color(0x26F59E0B) else Color(0x18D97706))
                                        .border(1.dp, if (isDark) Color(0x44F59E0B) else Color(0x33D97706), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = "Rescheduled",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
                                    )
                                }
                            }
                        }

                        // Unique Tinted Squircle Edit / Reschedule Button
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colorVariant.dotColor.copy(alpha = if (isDark) 0.16f else 0.10f))
                                .border(
                                    1.dp,
                                    colorVariant.dotColor.copy(alpha = if (isDark) 0.32f else 0.22f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onEditClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Edit or reschedule class",
                                tint = if (isDark) colorVariant.dotColor else colorVariant.heroAccentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Tags Row (Room & Duration)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    ) {
                        // Room Tag
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDark) Color(0x1AFFFFFF) else Color(0xFFF0F7FF))
                                .border(1.dp, if (isDark) Color(0x18FFFFFF) else Color(0xFFD6E8FA), RoundedCornerShape(20.dp))
                                .padding(horizontal = 9.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF93C5FD) else Color(0xFF0284C7),
                                modifier = Modifier.size(11.5.dp)
                            )
                            Text(
                                text = "Room ${extractCleanRoomNumber(classModel.room)}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                            )
                        }

                        // Duration & End Time Tag
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDark) Color(0x1AFFFFFF) else Color(0xFFF8FAFC))
                                .border(1.dp, if (isDark) Color(0x14FFFFFF) else Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                                .padding(horizontal = 9.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                modifier = Modifier.size(11.5.dp)
                            )
                            Text(
                                text = "Ends ${timeRange.endHour} ${timeRange.endAmPm} · ${parseClassDuration(classModel.timeSlot)}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            )
                        }
                    }

                    // Per-class Reminder Note / Alarm Badge / Online Join Link
                    val hasOnlineJoin = classModel.classType.equals("Online", ignoreCase = true) &&
                        classModel.meetingLink.startsWith("https://", ignoreCase = true)
                    val hasReminderBadge = classModel.reminderMinutes != null || classModel.reminderNote.isNotBlank()
                    if (hasOnlineJoin || hasReminderBadge) {
                        val cardContext = LocalContext.current
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            if (classModel.reminderMinutes != null) {
                                val isMuted = classModel.reminderMinutes == 0
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (isMuted) Color(0x1464748B) else Color(0x160284C7))
                                        .padding(horizontal = 8.dp, vertical = 2.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.Default.NotificationsOff else Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = if (isMuted) Color(0xFF64748B) else Color(0xFF0284C7),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = if (isMuted) "Muted" else "${classModel.reminderMinutes}m alert",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isMuted) Color(0xFF64748B) else Color(0xFF0284C7)
                                    )
                                }
                            }
                            if (classModel.reminderNote.isNotBlank()) {
                                Text(
                                    text = "Note: ${classModel.reminderNote}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (hasOnlineJoin) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFF0284C7))
                                        .clickable {
                                            try {
                                                cardContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(classModel.meetingLink)))
                                            } catch (_: Exception) {}
                                        }
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Join",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Attendance Self-Tracking Bar (hidden when class is cancelled today)
                    val isAttended = classModel.attendanceState == "attended"
                    val isMissed = classModel.attendanceState == "missed"

                    if (!classModel.isCancelledToday) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        // Attended Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(33.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isAttended -> Color(0xFF059669)
                                        isDark -> Color(0x14FFFFFF)
                                        else -> Color(0xFFF8FAFC)
                                    }
                                )
                                .border(
                                    width = if (isAttended) 1.5.dp else 1.dp,
                                    color = when {
                                        isAttended -> Color(0xFF059669)
                                        isDark -> Color(0x24FFFFFF)
                                        else -> Color(0xFFDCE6F2)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAttendanceChanged("attended")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Attended",
                                    tint = if (isAttended) Color.White else if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = "Attended",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (isAttended) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isAttended) Color.White else if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                                )
                            }
                        }

                        // Missed Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(33.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isMissed -> Color(0xFFE11D48)
                                        isDark -> Color(0x14FFFFFF)
                                        else -> Color(0xFFF8FAFC)
                                    }
                                )
                                .border(
                                    width = if (isMissed) 1.5.dp else 1.dp,
                                    color = when {
                                        isMissed -> Color(0xFFE11D48)
                                        isDark -> Color(0x24FFFFFF)
                                        else -> Color(0xFFDCE6F2)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAttendanceChanged("missed")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Missed",
                                    tint = if (isMissed) Color.White else if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48),
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = "Missed",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (isMissed) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isMissed) Color.White else if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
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

// ══════════════════════════════════════════════════════════════
// HELPER DATA & FUNCTIONS
// ══════════════════════════════════════════════════════════════
internal fun formatDayRoutineShareText(dayName: String, classes: List<ClassModel>): String {
    if (classes.isEmpty()) return "$dayName Routine: No classes scheduled."
    val sb = StringBuilder()
    sb.append("$dayName Routine (${classes.size} ${if (classes.size == 1) "class" else "classes"}):\n")
    classes.forEachIndexed { idx, cls ->
        val cleanRoom = extractCleanRoomNumber(cls.room)
        val statusSuffix = if (cls.isCancelledToday) " [CANCELLED]" else ""
        val typeSuffix = if (!cls.classType.equals("Theory", ignoreCase = true)) " [${cls.classType}]" else ""
        sb.append("${idx + 1}. ${cls.courseName}$typeSuffix · ${cls.timeSlot} · Room $cleanRoom$statusSuffix\n")
    }
    return sb.toString().trim()
}

internal fun formatSingleClassShareText(dayName: String, cls: ClassModel): String {
    val cleanRoom = extractCleanRoomNumber(cls.room)
    val typeSuffix = if (!cls.classType.equals("Theory", ignoreCase = true)) " (${cls.classType})" else ""
    val linkPart = if (cls.meetingLink.startsWith("https://", ignoreCase = true)) "\nJoin: ${cls.meetingLink}" else ""
    val notePart = if (cls.reminderNote.isNotBlank()) "\nNote: ${cls.reminderNote}" else ""
    val statusPart = if (cls.isCancelledToday) " [CANCELLED TODAY]" else ""
    return "$dayName Class: ${cls.courseName}$typeSuffix$statusPart\nTime: ${cls.timeSlot}\nRoom: $cleanRoom$notePart$linkPart"
}

internal fun findConflictingClass(
    dayClasses: List<ClassModel>,
    timeSlot: String,
    excludeClassId: String? = null
): ClassModel? {
    val parsedStart = startMinutes(timeSlot)
    val parsedEnd = endMinutes(timeSlot)
    if (!(timeSlot.contains("-") || timeSlot.contains("–")) || parsedStart !in 0..1440 || parsedEnd !in 0..1440 || parsedStart >= parsedEnd) {
        return null
    }
    return dayClasses.firstOrNull { existing ->
        if (excludeClassId != null && existing.id == excludeClassId) return@firstOrNull false
        val exStart = startMinutes(existing.timeSlot)
        val exEnd = endMinutes(existing.timeSlot)
        parsedStart < exEnd && parsedEnd > exStart
    }
}

internal fun heroGradientForVariant(variant: CardColorVariant): Triple<Color, Color, Color> {
    return when (variant) {
        CardColorVariant.BLUE -> Triple(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0x590284C7))   // Sapphire Sky
        CardColorVariant.GREEN -> Triple(Color(0xFF0D9488), Color(0xFF2DD4BF), Color(0x590D9488))  // Jade Teal
        CardColorVariant.AMBER -> Triple(Color(0xFFEA580C), Color(0xFFFB923C), Color(0x59EA580C))  // Sunset Coral
        CardColorVariant.PURPLE -> Triple(Color(0xFF4F46E5), Color(0xFF818CF8), Color(0x594F46E5)) // Royal Indigo
        CardColorVariant.ROSE -> Triple(Color(0xFFBE185D), Color(0xFFF472B6), Color(0x59BE185D))   // Velvet Rose
        CardColorVariant.CYAN -> Triple(Color(0xFF7C3AED), Color(0xFFC084FC), Color(0x597C3AED))   // Electric Orchid
    }
}

internal data class HeroRingDisplay(
    val topText: String,
    val subText: String,
    val progress: Float
)

internal fun computeHeroRingDisplay(
    statusPill: String,
    statusLabel: String,
    isLive: Boolean,
    liveProgress: Float?,
    hasClass: Boolean
): HeroRingDisplay {
    if (!hasClass) {
        return HeroRingDisplay(topText = "—", subText = "", progress = 0f)
    }
    if (isLive && liveProgress != null) {
        val pct = (liveProgress * 100).toInt().coerceIn(1, 100)
        return HeroRingDisplay(topText = "$pct%", subText = "live", progress = liveProgress.coerceIn(0.06f, 1f))
    }
    val lowerPill = statusPill.lowercase(Locale.ROOT)
    val lowerLabel = statusLabel.lowercase(Locale.ROOT)
    if (lowerPill.contains("done") || lowerPill.contains("completed") || lowerLabel.contains("completed")) {
        return HeroRingDisplay(topText = "Done", subText = "", progress = 1f)
    }
    if (lowerPill.contains("past") || lowerPill.contains("ended") || lowerLabel.startsWith("past")) {
        return HeroRingDisplay(topText = "Ended", subText = "", progress = 1f)
    }
    val dmMatch = Regex("""(\d+)\s*d(?:\s*(\d+)\s*h)?""", RegexOption.IGNORE_CASE).find(statusPill)
    if (dmMatch != null) {
        val days = dmMatch.groupValues[1].toIntOrNull() ?: 0
        val hours = dmMatch.groupValues[2].toIntOrNull() ?: 0
        val totalHours = days * 24 + hours
        val progress = (1f - (totalHours / 168f)).coerceIn(0.15f, 0.85f)
        return HeroRingDisplay(
            topText = "${days}d",
            subText = if (hours > 0) "${hours}h" else "left",
            progress = progress
        )
    }
    val hmMatch = Regex("""(\d+)\s*h(?:\s*(\d+)\s*m)?""", RegexOption.IGNORE_CASE).find(statusPill)
    if (hmMatch != null) {
        val hours = hmMatch.groupValues[1].toIntOrNull() ?: 0
        val mins = hmMatch.groupValues[2].toIntOrNull() ?: 0
        val totalMins = hours * 60 + mins
        val progress = (1f - (totalMins / 720f)).coerceIn(0.15f, 0.92f)
        return HeroRingDisplay(
            topText = "${hours}h",
            subText = if (mins > 0) "${mins}m" else "",
            progress = progress
        )
    }
    val mMatch = Regex("""(\d+)\s*m""", RegexOption.IGNORE_CASE).find(statusPill)
    if (mMatch != null) {
        val mins = mMatch.groupValues[1].toIntOrNull() ?: 0
        val progress = (1f - (mins / 120f)).coerceIn(0.35f, 0.96f)
        return HeroRingDisplay(topText = "${mins}m", subText = "left", progress = progress)
    }
    if (lowerLabel.contains("scheduled")) {
        return HeroRingDisplay(topText = "Soon", subText = "", progress = 0.25f)
    }
    return HeroRingDisplay(topText = "Ready", subText = "", progress = 0.65f)
}

internal fun formatWeekDayLegend(
    dayShortName: String,
    dateNumber: Int,
    monthLabel: String,
    classCount: Int
): String {
    val cleanDay = dayShortName.trim().lowercase(Locale.ROOT)
        .replaceFirstChar { it.titlecase(Locale.ROOT) }
    val dateSuffix = if (monthLabel.isNotBlank()) "$cleanDay $dateNumber $monthLabel" else "$cleanDay $dateNumber"
    return if (classCount > 0) {
        val noun = if (classCount == 1) "class" else "classes"
        "$classCount $noun on $dateSuffix"
    } else {
        "No classes on $dateSuffix"
    }
}

internal fun computeDayStripPillOffsetDp(
    totalWidthDp: Float,
    slotGapDp: Float,
    slotCount: Int,
    selectedSlotIndex: Int
): Float {
    if (slotCount <= 0 || totalWidthDp <= 0f) return 0f
    val safeGap = slotGapDp.coerceAtLeast(0f)
    val safeIndex = selectedSlotIndex.coerceIn(0, slotCount - 1)
    val slotWidth = ((totalWidthDp - safeGap * (slotCount - 1)) / slotCount).coerceAtLeast(0f)
    return (slotWidth + safeGap) * safeIndex
}

internal fun resolveDaySwitchDirection(
    scheduleDays: List<DayModel>,
    initialDayIndex: Int,
    targetDayIndex: Int
): Int {
    val initialSlot = scheduleDays.indexOfFirst { it.dayIndex == initialDayIndex }
    val targetSlot = scheduleDays.indexOfFirst { it.dayIndex == targetDayIndex }
    return if (initialSlot >= 0 && targetSlot >= 0) {
        if (targetSlot >= initialSlot) 1 else -1
    } else if (targetDayIndex >= initialDayIndex) {
        1
    } else {
        -1
    }
}

internal fun consumeHorizontalDayDragStep(
    accumulatedDragPx: Float,
    thresholdPx: Float,
    currentSlotIndex: Int,
    slotCount: Int
): Pair<Int?, Float> {
    if (thresholdPx <= 0f || slotCount <= 1 || currentSlotIndex !in 0 until slotCount) {
        return null to 0f
    }
    return when {
        accumulatedDragPx <= -thresholdPx -> {
            if (currentSlotIndex < slotCount - 1) {
                (currentSlotIndex + 1) to (accumulatedDragPx + thresholdPx)
            } else {
                null to 0f
            }
        }
        accumulatedDragPx >= thresholdPx -> {
            if (currentSlotIndex > 0) {
                (currentSlotIndex - 1) to (accumulatedDragPx - thresholdPx)
            } else {
                null to 0f
            }
        }
        else -> null to accumulatedDragPx
    }
}

private data class UpNextInfo(
    val classModel: ClassModel? = null,
    val nextClassModel: ClassModel? = null,
    val statusLabel: String,
    val statusPill: String,
    val isHappeningNow: Boolean = false,
    val isTodayCompleted: Boolean = false,
    val completedCount: Int = 0,
    val displayTitle: String? = null,
    val displayTime: String? = null,
    val roomBadgeTitle: String = "ROOM",
    val roomBadgeValue: String = "TBA",
    val nextStatusLabel: String = "UP NEXT",
    val nextStatusPill: String = "",
    val colorVariant: CardColorVariant? = null
)

private fun getStudentShortName(fullName: String): String {
    val clean = fullName.trim()
    if (clean.isBlank() || clean.equals("Student", ignoreCase = true) || clean.equals("--", ignoreCase = true)) {
        return ""
    }
    val tokens = clean.split(Regex("[\\s\\-_.]+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return ""
    val candidate = if (tokens.last().length > 2) {
        tokens.last()
    } else {
        tokens.firstOrNull { it.length > 2 } ?: tokens.first()
    }
    return candidate.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase(Locale.ROOT) }
}

private data class GreetingTheme(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val bgDarkStart: Color,
    val bgDarkEnd: Color,
    val bgLightStart: Color,
    val bgLightEnd: Color,
    val borderDarkStart: Color,
    val borderDarkEnd: Color,
    val borderLightStart: Color,
    val borderLightEnd: Color,
    val iconTintDark: Color,
    val iconTintLight: Color
)

private fun getDynamicGreetingTheme(cal: Calendar, fullName: String = ""): GreetingTheme {
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val shortName = getStudentShortName(fullName)
    val nameSuffix = if (shortName.isNotBlank()) ", $shortName" else ""

    return when {
        // Morning (5:00 AM - 11:59 AM): Golden/Amber Glass
        hour in 5..11 -> GreetingTheme(
            title = "Good morning$nameSuffix",
            icon = Icons.Default.WbSunny,
            bgDarkStart = Color(0x33F59E0B),
            bgDarkEnd = Color(0x14D97706),
            bgLightStart = Color(0x26F59E0B),
            bgLightEnd = Color(0x12FEF3C7),
            borderDarkStart = Color(0x59FBBF24),
            borderDarkEnd = Color(0x1FF59E0B),
            borderLightStart = Color(0x4DF59E0B),
            borderLightEnd = Color(0x20FDE68A),
            iconTintDark = Color(0xFFFBBF24),
            iconTintLight = Color(0xFFD97706)
        )
        // Afternoon (12:00 PM - 4:59 PM): Sky Blue / Cyan Glass
        hour in 12..16 -> GreetingTheme(
            title = "Good afternoon$nameSuffix",
            icon = Icons.Default.LocalCafe,
            bgDarkStart = Color(0x330EA5E9),
            bgDarkEnd = Color(0x140284C7),
            bgLightStart = Color(0x260284C7),
            bgLightEnd = Color(0x12E0F2FE),
            borderDarkStart = Color(0x5938BDF8),
            borderDarkEnd = Color(0x1F0EA5E9),
            borderLightStart = Color(0x4D0284C7),
            borderLightEnd = Color(0x20BAE6FD),
            iconTintDark = Color(0xFF38BDF8),
            iconTintLight = Color(0xFF0284C7)
        )
        // Evening (5:00 PM - 8:59 PM): Sunset Rose / Purple Glass
        hour in 17..20 -> GreetingTheme(
            title = "Good evening$nameSuffix",
            icon = Icons.Default.WbTwilight,
            bgDarkStart = Color(0x33EC4899),
            bgDarkEnd = Color(0x148B5CF6),
            bgLightStart = Color(0x26EC4899),
            bgLightEnd = Color(0x12FDF2F8),
            borderDarkStart = Color(0x59F472B6),
            borderDarkEnd = Color(0x1FA855F7),
            borderLightStart = Color(0x4DEC4899),
            borderLightEnd = Color(0x20FBCFE8),
            iconTintDark = Color(0xFFF472B6),
            iconTintLight = Color(0xFFDB2777)
        )
        // Night (9:00 PM - 4:59 AM): Starry Indigo / Violet Glass
        else -> GreetingTheme(
            title = "Good night$nameSuffix",
            icon = Icons.Default.Bedtime,
            bgDarkStart = Color(0x336366F1),
            bgDarkEnd = Color(0x144338CA),
            bgLightStart = Color(0x264F46E5),
            bgLightEnd = Color(0x12EEF2FF),
            borderDarkStart = Color(0x59818CF8),
            borderDarkEnd = Color(0x1F6366F1),
            borderLightStart = Color(0x4D6366F1),
            borderLightEnd = Color(0x20C7D2FE),
            iconTintDark = Color(0xFFA5B4FC),
            iconTintLight = Color(0xFF4F46E5)
        )
    }
}

private fun getDynamicGreetingSubtitle(cal: Calendar, uiState: StudentPortalUiState): String {
    val dateFormatted = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(cal.time)
    val todayIdx = getTodayDayIndex()
    val todayClasses = (uiState.classMap[todayIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }

    if (todayClasses.isEmpty()) {
        return "$dateFormatted · No classes scheduled"
    }

    val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val firstClass = todayClasses.first()
    val firstStartMins = startMinutes(firstClass.timeSlot)

    // 1. Before first class of the day
    if (currentMinutes < firstStartMins) {
        val firstTimeStr = firstClass.timeSlot.split("-", "–").firstOrNull()?.trim() ?: ""
        val countText = if (todayClasses.size == 1) "1 class today" else "${todayClasses.size} classes today"
        return if (firstTimeStr.isNotBlank()) {
            "$dateFormatted · Starts at $firstTimeStr · $countText"
        } else {
            "$dateFormatted · $countText"
        }
    }

    // 2. Check if a class is happening right now
    val isClassNow = todayClasses.any { cls ->
        val s = startMinutes(cls.timeSlot)
        val e = endMinutes(cls.timeSlot)
        currentMinutes in s..e
    }
    if (isClassNow) {
        return "$dateFormatted · Class in progress"
    }

    // 3. During the day: how many classes remain?
    val remainingClassesCount = todayClasses.count { cls ->
        startMinutes(cls.timeSlot) > currentMinutes
    }
    if (remainingClassesCount > 0) {
        val label = if (remainingClassesCount == 1) "1 class remaining" else "$remainingClassesCount classes remaining"
        return "$dateFormatted · $label"
    }

    // 4. After all classes have ended
    return "$dateFormatted · All classes completed"
}

private fun getUpNextClassInfo(uiState: StudentPortalUiState, currentTimeMillis: Long = System.currentTimeMillis()): UpNextInfo? {
    if (uiState.classMap.isEmpty() || uiState.classMap.values.all { it.isEmpty() }) {
        return null
    }

    val todayIdx = getTodayDayIndex()
    val selectedIdx = uiState.selectedDayIndex
    val isTodaySelected = uiState.currentWeekOffset == 0 && selectedIdx == todayIdx

    val cal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    if (isTodaySelected) {
        val todayClasses = (uiState.classMap[todayIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }
        if (todayClasses.isEmpty()) {
            val nextInfo = findNextActiveClassInfo(uiState, todayIdx)
            return UpNextInfo(
                classModel = null,
                statusLabel = "TODAY · DAY OFF",
                statusPill = "Recharge",
                isHappeningNow = false,
                displayTitle = "Day Off · Enjoy Today",
                displayTime = if (nextInfo != null) "Next: ${nextInfo.first} at ${nextInfo.third}" else "Free day · Relax & recharge",
                roomBadgeTitle = if (nextInfo != null) "NEXT" else "STATUS",
                roomBadgeValue = nextInfo?.second ?: "FREE",
                colorVariant = CardColorVariant.GREEN
            )
        }

        for (item in todayClasses) {
            val startMins = startMinutes(item.timeSlot)
            val endMins = endMinutes(item.timeSlot)

            if (currentMinutes in startMins..endMins) {
                val remainMins = endMins - currentMinutes
                val pillText = if (remainMins >= 60) "${remainMins / 60}h ${remainMins % 60}m left" else "${remainMins}m left"
                return UpNextInfo(
                    classModel = item,
                    statusLabel = "HAPPENING NOW",
                    statusPill = pillText,
                    isHappeningNow = true,
                    roomBadgeTitle = "ROOM",
                    roomBadgeValue = extractCleanRoomNumber(item.room),
                    colorVariant = CardColorVariant.GREEN
                )
            } else if (currentMinutes < startMins) {
                val diffMins = startMins - currentMinutes
                val pillText = if (diffMins >= 60) "Starts in ${diffMins / 60}h ${diffMins % 60}m" else "Starts in ${diffMins}m"
                val itemColorVariant = item.colorIndex?.let { CardColorVariant.forPaletteIndex(it) } ?: CardColorVariant.forCourse(item.courseName, isLive = false)
                return UpNextInfo(
                    classModel = item,
                    statusLabel = "UP NEXT TODAY",
                    statusPill = pillText,
                    isHappeningNow = false,
                    roomBadgeTitle = "ROOM",
                    roomBadgeValue = extractCleanRoomNumber(item.room),
                    colorVariant = itemColorVariant
                )
            }
        }

        // All classes today completed!
        // Search forward up to 6 days for the next class
        var foundNextClass: ClassModel? = null
        var foundNextDayLabel = ""
        var foundNextPill = ""

        for (offset in 1..6) {
            val futureDayIdx = (todayIdx + offset) % 7
            val futureClasses = (uiState.classMap[futureDayIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }
            if (futureClasses.isNotEmpty()) {
                val nextClass = futureClasses.first()
                foundNextClass = nextClass
                val futureDayObj = uiState.scheduleDays.find { it.dayIndex == futureDayIdx }
                val dayShort = futureDayObj?.shortName ?: ""
                
                val startMins = startMinutes(nextClass.timeSlot)
                val totalRemainingMinutes = (offset * 1440) + startMins - currentMinutes

                val remainingPillText = if (totalRemainingMinutes > 0) {
                    val hours = totalRemainingMinutes / 60
                    val mins = totalRemainingMinutes % 60
                    if (hours >= 24) {
                        val days = hours / 24
                        val remHours = hours % 24
                        if (remHours > 0) "Starts in ${days}d ${remHours}h" else "Starts in ${days}d"
                    } else if (hours > 0) {
                        if (mins > 0) "Starts in ${hours}h ${mins}m" else "Starts in ${hours}h"
                    } else {
                        "Starts in ${mins}m"
                    }
                } else {
                    "Starts soon"
                }

                if (offset == 1) {
                    foundNextDayLabel = "UP NEXT"
                    foundNextPill = remainingPillText
                } else {
                    foundNextDayLabel = "UP NEXT · ${dayShort.uppercase(Locale.ROOT)}"
                    foundNextPill = remainingPillText
                }
                break
            }
        }

        return UpNextInfo(
            classModel = null,
            nextClassModel = foundNextClass,
            statusLabel = "TODAY'S SCHEDULE",
            statusPill = "Completed",
            isHappeningNow = false,
            isTodayCompleted = true,
            completedCount = todayClasses.size,
            displayTitle = "All classes completed for today!",
            displayTime = "${todayClasses.size} ${if (todayClasses.size == 1) "class" else "classes"} done",
            roomBadgeTitle = "STATUS",
            roomBadgeValue = "DONE",
            nextStatusLabel = foundNextDayLabel.ifEmpty { "UP NEXT" },
            nextStatusPill = foundNextPill.ifEmpty { "Next class" }
        )
    } else {
        val selectedDayObj = uiState.scheduleDays.find { it.dayIndex == selectedIdx }
        val dayName = selectedDayObj?.shortName?.let { getDayFullName(it) } ?: "Selected Day"
        val selectedClasses = (uiState.classMap[selectedIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }

        if (selectedClasses.isEmpty()) {
            val nextInfo = findNextActiveClassInfo(uiState, selectedIdx)
            return UpNextInfo(
                classModel = null,
                statusLabel = "${dayName.uppercase(Locale.ROOT)} · DAY OFF",
                statusPill = "Free Day",
                isHappeningNow = false,
                displayTitle = "Day Off · Enjoy $dayName",
                displayTime = if (nextInfo != null) "Next: ${nextInfo.first} at ${nextInfo.third}" else "Free day · Relax & recharge",
                roomBadgeTitle = if (nextInfo != null) "NEXT" else "STATUS",
                roomBadgeValue = nextInfo?.second ?: "FREE",
                colorVariant = CardColorVariant.GREEN
            )
        }

        val firstClass = selectedClasses.first()
        val variant = firstClass.colorIndex?.let { CardColorVariant.forPaletteIndex(it) } ?: CardColorVariant.forCourse(firstClass.courseName, isLive = false)
        val dayDelta = (uiState.currentWeekOffset * 7) + (selectedIdx - todayIdx)
        val firstStartMins = startMinutes(firstClass.timeSlot)
        val remainingMins = (dayDelta * 1440) + firstStartMins - currentMinutes
        val isPastDay = dayDelta < 0 || (dayDelta == 0 && remainingMins < 0)
        val scheduledLabel = if (isPastDay) {
            "PAST · ${dayName.uppercase(Locale.ROOT)}"
        } else {
            "SCHEDULED FOR ${dayName.uppercase(Locale.ROOT)}"
        }
        val scheduledPill = when {
            isPastDay -> "Ended"
            remainingMins >= 1440 -> {
                val days = remainingMins / 1440
                val remHours = (remainingMins % 1440) / 60
                if (remHours > 0) "Starts in ${days}d ${remHours}h" else "Starts in ${days}d"
            }
            remainingMins >= 60 -> {
                val hours = remainingMins / 60
                val mins = remainingMins % 60
                if (mins > 0) "Starts in ${hours}h ${mins}m" else "Starts in ${hours}h"
            }
            remainingMins > 0 -> "Starts in ${remainingMins}m"
            else -> "Soon"
        }
        return UpNextInfo(
            classModel = firstClass,
            statusLabel = scheduledLabel,
            statusPill = scheduledPill,
            isHappeningNow = false,
            roomBadgeTitle = "ROOM",
            roomBadgeValue = extractCleanRoomNumber(firstClass.room),
            colorVariant = variant
        )
    }
}

private fun findNextActiveClassInfo(
    uiState: StudentPortalUiState,
    fromDayIdx: Int
): Triple<String, String, String>? {
    for (step in 1..6) {
        val nextDayIdx = (fromDayIdx + step) % 7
        val classes = (uiState.classMap[nextDayIdx] ?: emptyList()).sortedBy { startMinutes(it.timeSlot) }
        if (classes.isNotEmpty()) {
            val nextDayObj = uiState.scheduleDays.find { it.dayIndex == nextDayIdx }
            val shortName = nextDayObj?.shortName?.uppercase(Locale.ROOT) ?: "NEXT"
            val fullName = nextDayObj?.shortName?.let { getDayFullName(it) } ?: "Next Day"
            val time = classes.first().timeSlot.split("-", "–").firstOrNull()?.trim() ?: classes.first().timeSlot
            return Triple(fullName, shortName, time)
        }
    }
    return null
}

private fun extractTimeParts(timeSlot: String): Pair<String, String> {
    val startTime = timeSlot.split("-", "–").firstOrNull()?.trim() ?: timeSlot
    val parts = startTime.split("\\s+".toRegex())
    val hourPart = parts.firstOrNull() ?: startTime
    val amPmPart = if (parts.size > 1) parts[1].uppercase(Locale.ROOT) else "AM"
    return Pair(hourPart, amPmPart)
}

private fun extractCleanRoomNumber(room: String): String {
    val clean = room.replace("Room", "", ignoreCase = true).replace("ROOM", "", ignoreCase = true).trim()
    return clean.ifEmpty { "TBA" }
}

internal enum class CardColorVariant(
    val dotColor: Color,
    val segmentColor: Color,
    val gradientColors: List<Color>,
    val cardBgDark: Color,
    val cardBgLight: Color,
    val borderDark: Color,
    val borderLight: Color,
    val heroGradientsLight: List<Color>,
    val heroGradientsDark: List<Color>,
    val heroAccentColor: Color
) {
    BLUE(
        dotColor = Color(0xFF3B82F6),
        segmentColor = Color(0x333B82F6),
        gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),
        cardBgDark = Color(0x123B82F6),
        cardBgLight = Color(0x0C3B82F6),
        borderDark = Color(0x263B82F6),
        borderLight = Color(0x263B82F6),
        heroGradientsLight = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF3B82F6)),
        heroGradientsDark = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF2563EB)),
        heroAccentColor = Color(0xFF2563EB)
    ),
    PURPLE(
        dotColor = Color(0xFF8B5CF6),
        segmentColor = Color(0x338B5CF6),
        gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF7C3AED)),
        cardBgDark = Color(0x128B5CF6),
        cardBgLight = Color(0x0C8B5CF6),
        borderDark = Color(0x268B5CF6),
        borderLight = Color(0x268B5CF6),
        heroGradientsLight = listOf(Color(0xFF6D28D9), Color(0xFF7C3AED), Color(0xFF8B5CF6)),
        heroGradientsDark = listOf(Color(0xFF1E1035), Color(0xFF3B1D6D), Color(0xFF5B21B6)),
        heroAccentColor = Color(0xFF7C3AED)
    ),
    AMBER(
        dotColor = Color(0xFFF59E0B),
        segmentColor = Color(0x33F59E0B),
        gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
        cardBgDark = Color(0x12F59E0B),
        cardBgLight = Color(0x0CF59E0B),
        borderDark = Color(0x26F59E0B),
        borderLight = Color(0x26F59E0B),
        heroGradientsLight = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFB923C)),
        heroGradientsDark = listOf(Color(0xFF451A03), Color(0xFF78350F), Color(0xFFB45309)),
        heroAccentColor = Color(0xFFD97706)
    ),
    CYAN(
        dotColor = Color(0xFF06B6D4),
        segmentColor = Color(0x3306B6D4),
        gradientColors = listOf(Color(0xFF06B6D4), Color(0xFF0891B2)),
        cardBgDark = Color(0x1206B6D4),
        cardBgLight = Color(0x0C06B6D4),
        borderDark = Color(0x2606B6D4),
        borderLight = Color(0x2606B6D4),
        heroGradientsLight = listOf(Color(0xFF0891B2), Color(0xFF06B6D4), Color(0xFF22D3EE)),
        heroGradientsDark = listOf(Color(0xFF082F49), Color(0xFF0C4A6E), Color(0xFF0284C7)),
        heroAccentColor = Color(0xFF0891B2)
    ),
    ROSE(
        dotColor = Color(0xFFF43F5E),
        segmentColor = Color(0x33F43F5E),
        gradientColors = listOf(Color(0xFFF43F5E), Color(0xFFE11D48)),
        cardBgDark = Color(0x12F43F5E),
        cardBgLight = Color(0x0CF43F5E),
        borderDark = Color(0x26F43F5E),
        borderLight = Color(0x26F43F5E),
        heroGradientsLight = listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFFB7185)),
        heroGradientsDark = listOf(Color(0xFF4C0519), Color(0xFF881337), Color(0xFF9F1239)),
        heroAccentColor = Color(0xFFE11D48)
    ),
    GREEN(
        dotColor = Color(0xFF10B981),
        segmentColor = Color(0x3310B981),
        gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
        cardBgDark = Color(0x1210B981),
        cardBgLight = Color(0x0C10B981),
        borderDark = Color(0x2610B981),
        borderLight = Color(0x2610B981),
        heroGradientsLight = listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981)),
        heroGradientsDark = listOf(Color(0xFF022C22), Color(0xFF064E3B), Color(0xFF059669)),
        heroAccentColor = Color(0xFF059669)
    );

    companion object {
        fun forCourse(courseName: String, isLive: Boolean = false): CardColorVariant {
            if (isLive) return GREEN
            val clean = courseName.trim().uppercase()
            val scheduleVariants = listOf(BLUE, PURPLE, AMBER, CYAN, ROSE)
            val hash = Math.abs(clean.hashCode())
            return scheduleVariants[hash % scheduleVariants.size]
        }

        fun forIndex(index: Int): CardColorVariant {
            val scheduleVariants = listOf(BLUE, PURPLE, AMBER, CYAN, ROSE)
            return scheduleVariants[index % scheduleVariants.size]
        }

        fun forPaletteIndex(index: Int): CardColorVariant {
            return when (index) {
                0 -> BLUE
                1 -> GREEN
                2 -> AMBER
                3 -> PURPLE
                4 -> ROSE
                5 -> CYAN
                else -> BLUE
            }
        }
    }
}

private fun getDayFullName(shortName: String): String {
    return when (shortName) {
        "SAT" -> "Saturday"
        "SUN" -> "Sunday"
        "MON" -> "Monday"
        "TUE" -> "Tuesday"
        "WED" -> "Wednesday"
        "THU" -> "Thursday"
        "FRI" -> "Friday"
        else -> shortName
    }
}

@Composable
private fun AddClassBottomSheetContent(
    selectedDayName: String,
    initialManualMode: Boolean = true,
    scheduleDays: List<DayModel> = emptyList(),
    selectedDayIndex: Int = 0,
    onSelectDay: (Int) -> Unit = {},
    existingClasses: List<ClassModel> = emptyList(),
    classMap: Map<Int, List<ClassModel>> = emptyMap(),
    editingClass: ClassModel? = null,
    onAddClass: (courseName: String, timeSlot: String, room: String, colorIndex: Int, reminderMinutes: Int?, reminderNote: String, classType: String, meetingLink: String) -> Unit,
    onUpdateClass: (originalClass: ClassModel, courseName: String, timeSlot: String, room: String, targetDayIndex: Int, colorIndex: Int, isReschedule: Boolean, reminderMinutes: Int?, reminderNote: String, classType: String, meetingLink: String) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onDeleteSingleClass: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onRevertClass: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onToggleCancelClassToday: (classModel: ClassModel, dayIndex: Int) -> Unit = { _, _ -> },
    onDuplicateClassToDay: (classModel: ClassModel, targetDayIndex: Int) -> Unit = { _, _ -> },
    onScanCamera: () -> Unit,
    onChooseGallery: () -> Unit,
    onDeleteRoutine: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isInspection = LocalInspectionMode.current
    val routineRepo = remember(context, isInspection) { if (isInspection) null else RoutineRepository(context) }
    val isEditing = editingClass != null
    var isManualMode by remember(initialManualMode, isEditing) { mutableStateOf(if (isEditing) true else initialManualMode) }
    var isRescheduleMode by remember(editingClass) { mutableStateOf(editingClass?.isRescheduled == true) }

    val initialCourse = remember(editingClass) {
        editingClass?.let { cls ->
            if (cls.courseName.contains("(")) cls.courseName.substringBefore("(").trim() else cls.courseName.trim()
        } ?: ""
    }
    val initialFaculty = remember(editingClass) {
        editingClass?.let { cls ->
            if (cls.courseName.contains("(") && cls.courseName.contains(")")) {
                cls.courseName.substringAfter("(").substringBefore(")").trim()
            } else ""
        } ?: ""
    }
    val initialRoom = remember(editingClass) {
        editingClass?.let { cls ->
            val r = cls.room.trim()
            if (r.startsWith("Room", ignoreCase = true)) r.removePrefix("Room").trim() else r
        } ?: ""
    }
    val initialTime = remember(editingClass) {
        editingClass?.timeSlot ?: ""
    }
    val initialColor = remember(editingClass, isInspection) {
        editingClass?.colorIndex ?: editingClass?.let { cls ->
            routineRepo?.getClassAccentColor(cls.id, cls.courseName)
        } ?: 0
    }

    var courseName by remember(editingClass) { mutableStateOf(initialCourse) }
    var faculty by remember(editingClass) { mutableStateOf(initialFaculty) }
    var timeSlot by remember(editingClass) { mutableStateOf(initialTime) }
    var room by remember(editingClass) { mutableStateOf(initialRoom) }
    val initialDayIndex = remember(editingClass) { selectedDayIndex }
    var courseError by remember(editingClass) { mutableStateOf(false) }
    var timeFormatError by remember(editingClass) { mutableStateOf<String?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showSingleDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteOptionsDialog by remember { mutableStateOf(false) }
    var selectedAccentIndex by remember(editingClass) { mutableStateOf(initialColor.coerceIn(0, 5)) }
    val initialReminderMinutes = remember(editingClass) { editingClass?.reminderMinutes }
    val initialReminderNote = remember(editingClass) { editingClass?.reminderNote ?: "" }
    val initialClassType = remember(editingClass) { editingClass?.classType?.ifBlank { "Theory" } ?: "Theory" }
    val initialMeetingLink = remember(editingClass) { editingClass?.meetingLink ?: "" }
    var reminderMinutes by remember(editingClass) { mutableStateOf(initialReminderMinutes) }
    var reminderNote by remember(editingClass) { mutableStateOf(initialReminderNote) }
    var classType by remember(editingClass) { mutableStateOf(initialClassType) }
    var meetingLink by remember(editingClass) { mutableStateOf(initialMeetingLink) }
    val sheetScrollState = rememberScrollState()
    val isDark = LocalIsDarkTheme.current

    val accentPalettes = remember {
        listOf(
            listOf(Color(0xFF0284C7), Color(0xFF38BDF8)), // Sapphire Sky
            listOf(Color(0xFF0D9488), Color(0xFF2DD4BF)), // Jade Teal
            listOf(Color(0xFFEA580C), Color(0xFFFB923C)), // Sunset Coral
            listOf(Color(0xFF4F46E5), Color(0xFF818CF8)), // Royal Indigo
            listOf(Color(0xFFBE185D), Color(0xFFF472B6)), // Velvet Rose
            listOf(Color(0xFF7C3AED), Color(0xFFC084FC))  // Electric Orchid
        )
    }
    val currentPalette = accentPalettes[selectedAccentIndex.coerceIn(0, accentPalettes.size - 1)]

    val popularTimeSlots = remember {
        listOf(
            "08:15 AM - 09:45 AM",
            "09:45 AM - 11:15 AM",
            "11:15 AM - 12:45 PM",
            "01:15 PM - 02:45 PM",
            "02:45 PM - 04:15 PM",
            "04:15 PM - 05:45 PM"
        )
    }

    val recentCourses = remember(existingClasses) {
        existingClasses.map { it.courseName.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(6)
    }

    // 1. Delete Options Dialog (Custom Themed Glass Dialog)
    if (showDeleteOptionsDialog) {
        RoutineThemedDialog(
            isDark = isDark,
            icon = Icons.Default.Delete,
            iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
            title = "Delete Options",
            subtitle = "Choose what you want to remove",
            onDismiss = { showDeleteOptionsDialog = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (editingClass != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) Color(0x1F3B82F6) else Color(0x100066FF),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color(0x333B82F6) else Color(0x260066FF)
                        ),
                        onClick = {
                            showDeleteOptionsDialog = false
                            showSingleDeleteConfirmDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (isDark) Color(0x333B82F6) else Color(0x1A0066FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Remove This Class",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Only remove ${editingClass.courseName} from $selectedDayName",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0x1FEF4444) else Color(0x10DC2626),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color(0x33EF4444) else Color(0x26DC2626)
                    ),
                    onClick = {
                        showDeleteOptionsDialog = false
                        showDeleteConfirmDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isDark) Color(0x33EF4444) else Color(0x1ADC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Remove Entire Routine",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                            )
                            Text(
                                text = "Permanently delete all scheduled classes",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                OutlinedButton(
                    onClick = { showDeleteOptionsDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF283A55) else Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                    )
                }
            }
        }
    }

    // Delete Routine Confirmation Dialog
    if (showDeleteConfirmDialog) {
        RoutineThemedDialog(
            isDark = isDark,
            icon = Icons.Default.Delete,
            iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
            title = "Delete Entire Routine?",
            subtitle = "This action cannot be undone",
            onDismiss = { showDeleteConfirmDialog = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "This will permanently remove your entire class routine schedule across all days.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDeleteConfirmDialog = false },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF283A55) else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                        )
                    }

                    Button(
                        onClick = {
                            showDeleteConfirmDialog = false
                            onDeleteRoutine()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Delete All",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Single Class Delete Confirmation Dialog (in Edit Mode)
    if (showSingleDeleteConfirmDialog && editingClass != null) {
        RoutineThemedDialog(
            isDark = isDark,
            icon = Icons.Default.Delete,
            iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
            title = "Delete Class?",
            subtitle = "Remove from $selectedDayName schedule",
            onDismiss = { showSingleDeleteConfirmDialog = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Are you sure you want to remove ${editingClass.courseName} from your schedule?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSingleDeleteConfirmDialog = false },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF283A55) else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                        )
                    }

                    Button(
                        onClick = {
                            showSingleDeleteConfirmDialog = false
                            onDeleteSingleClass(editingClass, selectedDayIndex)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Delete",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .verticalScroll(sheetScrollState)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Row: In edit mode shows clean Edit header; in normal mode shows Sleek Segmented Switcher & Safe Options
        if (isEditing) {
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(currentPalette.first().copy(alpha = if (isDark) 0.22f else 0.12f))
                            .border(1.dp, currentPalette.first().copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = currentPalette.first(),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isRescheduleMode) "Move / Reschedule" else "Edit Details",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isRescheduleMode) "Shift class for this week only" else "Update permanent weekly routine",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Delete Single Class Button in Edit Mode
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0x1FEF4444) else Color(0x14EF4444))
                        .border(
                            1.dp,
                            if (isDark) Color(0x33EF4444) else Color(0x26EF4444),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showDeleteOptionsDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Class",
                        tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2-Tab Mode Switch: Zero-reflow sliding pill (Edit Details vs Move / Reschedule)
            val modeIndex = if (isRescheduleMode) 1 else 0
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF0E1629) else Color(0xFFF1F5F9))
                    .border(
                        1.dp,
                        if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp)
            ) {
                val halfWidth = maxWidth / 2
                val modeOffset by animateDpAsState(
                    targetValue = halfWidth * modeIndex,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                    label = "editSheetModeSlide"
                )

                Box(
                    modifier = Modifier
                        .offset(x = modeOffset)
                        .width(halfWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(colors = currentPalette))
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    listOf(false to "Edit Details", true to "Move / Reschedule").forEach { (resched, label) ->
                        val selected = isRescheduleMode == resched
                        val textColor by animateColorAsState(
                            targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(180),
                            label = "editModeText_$label"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        isRescheduleMode = resched
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
            // Segmented Control Pill Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                    .border(
                        1.dp,
                        if (isDark) Color(0x33FFFFFF) else Color(0x1F000000),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Manual Entry Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isManualMode) {
                                    if (isDark) Color(0xFF334155) else Color.White
                                } else Color.Transparent
                            )
                            .then(
                                if (isManualMode) {
                                    Modifier.border(
                                        1.dp,
                                        if (isDark) Color(0x33FFFFFF) else Color(0x1A000000),
                                        RoundedCornerShape(10.dp)
                                    )
                                } else Modifier
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isManualMode = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isManualMode) Color(0xFF2563EB)
                                else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Manual Entry",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = if (isManualMode) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isManualMode) (if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A))
                                else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            )
                        }
                    }

                    // AI Routine Scan Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (!isManualMode) {
                                    if (isDark) Color(0xFF334155) else Color.White
                                } else Color.Transparent
                            )
                            .then(
                                if (!isManualMode) {
                                    Modifier.border(
                                        1.dp,
                                        if (isDark) Color(0x33FFFFFF) else Color(0x1A000000),
                                        RoundedCornerShape(10.dp)
                                    )
                                } else Modifier
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isManualMode = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DocumentScanner,
                                contentDescription = null,
                                tint = if (!isManualMode) currentPalette.first()
                                else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Routine Scan",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = if (!isManualMode) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (!isManualMode) (if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A))
                                else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }

        // Symmetrical 7-Day Week Strip with Zero-Reflow Sliding Pill
        if (scheduleDays.isNotEmpty()) {
            val activeDaySlot = scheduleDays.indexOfFirst { it.dayIndex == selectedDayIndex }.coerceAtLeast(0)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF0E1629) else Color(0xFFF1F5F9))
                    .border(
                        1.dp,
                        if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp)
            ) {
                val daySlotW = maxWidth / scheduleDays.size
                val dayPillX by animateDpAsState(
                    targetValue = daySlotW * activeDaySlot,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                    label = "sheetDaySlide"
                )

                Box(
                    modifier = Modifier
                        .offset(x = dayPillX)
                        .width(daySlotW)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(colors = currentPalette))
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    scheduleDays.forEach { day ->
                        val isSelected = day.dayIndex == selectedDayIndex
                        val dayColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(160),
                            label = "sheetDayTxt_${day.dayIndex}"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (!isSelected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectDay(day.dayIndex)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.shortName,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = dayColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = isManualMode,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "SheetModeSwitch"
        ) { manualMode ->
            if (manualMode) {
                var showSwapCourse by remember(editingClass, isRescheduleMode) { mutableStateOf(false) }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isEditing && isRescheduleMode && editingClass != null) {
                        // Clear "Moving: ..." Summary Card for Reschedule Mode
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = currentPalette.first().copy(alpha = if (isDark) 0.14f else 0.08f),
                            border = BorderStroke(1.dp, currentPalette.first().copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Moving: ${editingClass.courseName}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Current: ${editingClass.timeSlot} · ${editingClass.room}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        // 1. SLEEK CARD COLOR PALETTE PICKER (Clean equal swatches + outer focus ring)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDark) Color(0xFF0E1629) else Color(0xFFF8FAFC))
                                .border(
                                    1.dp,
                                    if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Accent Color",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Syncs Hero & timeline card",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                accentPalettes.forEachIndexed { index, palette ->
                                    val isSelected = selectedAccentIndex == index
                                    val swatchScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.12f else 1.0f,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                                        label = "colorSwatchScale_$index"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .graphicsLayer {
                                                scaleX = swatchScale
                                                scaleY = swatchScale
                                            }
                                            .clip(CircleShape)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(2.dp, palette.first(), CircleShape)
                                                } else Modifier
                                            )
                                            .padding(3.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(palette))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedAccentIndex = index
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isEditing && isRescheduleMode) {
                        // Optional "Swap to another course?" toggle in Reschedule Mode
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xFF131B2E) else Color.White,
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0)),
                            shadowElevation = if (isDark) 0.dp else 1.dp,
                            onClick = { showSwapCourse = !showSwapCourse },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Swap to another course?",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Turn on only if a different course is taking this slot",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                GlassySmoothSwitch(
                                    checked = showSwapCourse,
                                    onCheckedChange = { showSwapCourse = it }
                                )
                            }
                        }
                    }

                    // Show Quick Fill only when adding a new class OR when Swap Course is toggled on in Reschedule
                    if ((!isEditing || (isRescheduleMode && showSwapCourse)) && recentCourses.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Quick Fill from Routine",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                recentCourses.forEach { courseStr ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF))
                                            .border(
                                                1.dp,
                                                if (isDark) Color(0x333B82F6) else Color(0xFFBFDBFE),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                val parenStart = courseStr.indexOf('(')
                                                val parenEnd = courseStr.indexOf(')')
                                                if (parenStart != -1 && parenEnd != -1 && parenEnd > parenStart) {
                                                    courseName = courseStr.substring(0, parenStart).trim()
                                                    faculty = courseStr.substring(parenStart + 1, parenEnd).trim()
                                                } else {
                                                    courseName = courseStr
                                                }
                                                courseError = false
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = courseStr,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Show Course & Faculty inputs in Add/Edit Details, OR when Swap Course is ON in Reschedule
                    if (!isEditing || !isRescheduleMode || showSwapCourse) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            ModernSheetInputField(
                                value = courseName,
                                onValueChange = {
                                    courseName = it
                                    if (it.isNotBlank()) courseError = false
                                },
                                label = "Course Code",
                                placeholder = "e.g., CSE 210",
                                icon = Icons.Default.Description,
                                accentColor = currentPalette.first(),
                                isDark = isDark,
                                isError = courseError,
                                imeAction = ImeAction.Next,
                                modifier = Modifier.weight(1.3f)
                            )

                            ModernSheetInputField(
                                value = faculty,
                                onValueChange = { faculty = it },
                                label = "Faculty",
                                placeholder = "e.g., MDSS",
                                icon = Icons.Default.Person,
                                accentColor = currentPalette.first(),
                                isDark = isDark,
                                imeAction = ImeAction.Next,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        if (courseError) {
                            Text(
                                text = "Please enter the course name",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    // Show Popular Time Slots only when Adding OR Rescheduling (hidden in Edit Details for cleanliness)
                    if (!isEditing || isRescheduleMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Popular Time Slots",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                popularTimeSlots.forEach { slot ->
                                    val isSelected = timeSlot == slot
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) currentPalette.first().copy(alpha = if (isDark) 0.22f else 0.12f)
                                                else (if (isDark) Color(0xFF131B2E) else Color.White)
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) currentPalette.first()
                                                else if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { timeSlot = slot }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = slot,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) currentPalette.first()
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. TIME SLOT & ROOM NO (Compact 2-column row)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModernSheetInputField(
                            value = timeSlot,
                            onValueChange = { timeSlot = it },
                            label = "Time Slot",
                            placeholder = "08:15 AM - 09:45 AM",
                            icon = Icons.Default.AccessTime,
                            accentColor = currentPalette.first(),
                            isDark = isDark,
                            imeAction = ImeAction.Next,
                            modifier = Modifier.weight(1.45f)
                        )

                        ModernSheetInputField(
                            value = room,
                            onValueChange = { room = it },
                            label = "Room",
                            placeholder = "2810",
                            icon = Icons.Default.Home,
                            accentColor = currentPalette.first(),
                            isDark = isDark,
                            imeAction = ImeAction.Done,
                            modifier = Modifier.weight(0.75f)
                        )
                    }

                    // 6b. Class Type Selector (Theory / Lab / Online) + Online Link
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Class Type",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Theory", "Lab", "Online").forEach { typeOpt ->
                                val isSel = classType.equals(typeOpt, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSel) currentPalette.first()
                                            else if (isDark) Color(0xFF131B2E) else Color.White
                                        )
                                        .border(
                                            1.dp,
                                            if (isSel) currentPalette.first()
                                            else if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            classType = typeOpt
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = typeOpt,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (classType.equals("Online", ignoreCase = true)) {
                            ModernSheetInputField(
                                value = meetingLink,
                                onValueChange = { meetingLink = it },
                                label = "Online Class Link (Meet / Zoom)",
                                placeholder = "https://meet.google.com/...",
                                icon = Icons.Default.Link,
                                accentColor = currentPalette.first(),
                                isDark = isDark,
                                imeAction = ImeAction.Done,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 6c. Per-Class Alarm Reminder Chips + Optional Note
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Class Alarm Reminder",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val reminderOptions: List<Pair<String, Int?>> = listOf(
                            "Default" to null,
                            "Off" to 0,
                            "5m" to 5,
                            "10m" to 10,
                            "15m" to 15,
                            "30m" to 30
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            reminderOptions.forEach { (label, minsVal) ->
                                val isSel = reminderMinutes == minsVal
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSel) currentPalette.first()
                                            else if (isDark) Color(0xFF131B2E) else Color.White
                                        )
                                        .border(
                                            1.dp,
                                            if (isSel) currentPalette.first()
                                            else if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            reminderMinutes = minsVal
                                        }
                                        .padding(horizontal = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        ModernSheetInputField(
                            value = reminderNote,
                            onValueChange = { reminderNote = it },
                            label = "Alarm Note (Optional)",
                            placeholder = "e.g. Quiz, bring lab coat",
                            icon = Icons.Default.Notifications,
                            accentColor = currentPalette.first(),
                            isDark = isDark,
                            imeAction = ImeAction.Done,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 6d. Edit-Mode Quick Actions: Cancel Only Today, Share Class, Copy to Another Day
                    if (isEditing && editingClass != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isCancelled = editingClass.isCancelledToday
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCancelled) Color(0x1810B981) else Color(0x14EF4444),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCancelled) Color(0x4010B981) else Color(0x38EF4444)
                                ),
                                onClick = { onToggleCancelClassToday(editingClass, selectedDayIndex) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isCancelled) Icons.Default.Refresh else Icons.Default.Block,
                                        contentDescription = null,
                                        tint = if (isCancelled) Color(0xFF059669) else Color(0xFFDC2626),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCancelled) "Restore Today" else "Cancel Today",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCancelled) Color(0xFF059669) else Color(0xFFDC2626)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0x1F3B82F6) else Color(0x120066FF),
                                border = BorderStroke(1.dp, if (isDark) Color(0x3360A5FA) else Color(0x280066FF)),
                                onClick = {
                                    val shareText = formatSingleClassShareText(selectedDayName, editingClass)
                                    try {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Class"))
                                    } catch (_: Exception) {
                                        onShowToast("Unable to share class")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Share Class",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF)
                                    )
                                }
                            }
                        }

                        if (scheduleDays.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Copy to Another Day",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    scheduleDays.filter { it.dayIndex != selectedDayIndex }.forEach { dayOpt ->
                                        Box(
                                            modifier = Modifier
                                                .height(32.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isDark) Color(0xFF131B2E) else Color.White)
                                                .border(1.dp, if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDuplicateClassToDay(editingClass, dayOpt.dayIndex)
                                                }
                                                .padding(horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "+ ${dayOpt.shortName}",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 7. Conflict Detection & No-Change Check
                    val effectiveSlot = timeSlot.ifBlank {
                        if (isEditing && editingClass != null) editingClass.timeSlot else "08:15 AM - 09:45 AM"
                    }
                    val parsedStart = startMinutes(effectiveSlot)
                    val parsedEnd = endMinutes(effectiveSlot)
                    val isTimeValid = (effectiveSlot.contains("-") || effectiveSlot.contains("–")) &&
                        parsedStart in 0..1440 && parsedEnd in 0..1440 && parsedStart < parsedEnd

                    val conflictingClass = remember(classMap, selectedDayIndex, effectiveSlot, editingClass?.id, isTimeValid) {
                        if (!isTimeValid) null
                        else findConflictingClass(
                            dayClasses = classMap[selectedDayIndex] ?: emptyList(),
                            timeSlot = effectiveSlot,
                            excludeClassId = editingClass?.id
                        )
                    }

                    val hasChanges = if (!isEditing) {
                        true
                    } else {
                        selectedDayIndex != initialDayIndex ||
                            courseName.trim() != initialCourse ||
                            faculty.trim() != initialFaculty ||
                            timeSlot.trim() != initialTime ||
                            room.trim() != initialRoom ||
                            selectedAccentIndex != initialColor ||
                            reminderMinutes != initialReminderMinutes ||
                            reminderNote.trim() != initialReminderNote ||
                            classType != initialClassType ||
                            meetingLink.trim() != initialMeetingLink
                    }

                    if (timeFormatError != null) {
                        Text(
                            text = timeFormatError!!,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    if (conflictingClass != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0x26EF4444) else Color(0x14DC2626),
                            border = BorderStroke(1.dp, if (isDark) Color(0x44EF4444) else Color(0x33DC2626)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Time conflict with ${conflictingClass.courseName} (${conflictingClass.timeSlot})",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isEditing && editingClass?.isRescheduled == true) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0x1FF59E0B) else Color(0x14D97706),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Color(0x44F59E0B) else Color(0x33D97706)
                            ),
                            onClick = { onRevertClass(editingClass, selectedDayIndex) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Revert to Original Routine",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
                                )
                            }
                        }
                    }

                    val canSubmit = hasChanges && conflictingClass == null

                    // 8. PRIMARY SAVE BUTTON
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(
                                elevation = if (canSubmit) 8.dp else 0.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = currentPalette.first().copy(alpha = 0.45f),
                                spotColor = currentPalette.first().copy(alpha = 0.45f)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (canSubmit) {
                                    Modifier.background(brush = Brush.linearGradient(colors = currentPalette))
                                } else {
                                    Modifier.background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                                }
                            )
                            .border(
                                1.dp,
                                if (canSubmit) Color.White.copy(alpha = 0.25f)
                                else if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (!hasChanges) {
                                    onShowToast("No changes made")
                                    return@clickable
                                }
                                if (!isTimeValid) {
                                    timeFormatError = "Use format like 08:15 AM - 09:45 AM"
                                    return@clickable
                                }
                                timeFormatError = null
                                if (conflictingClass != null) {
                                    onShowToast("Slot already has ${conflictingClass.courseName}")
                                    return@clickable
                                }
                                if (courseName.isBlank()) {
                                    courseError = true
                                } else {
                                    courseError = false
                                    val fullDisplay = if (faculty.isNotBlank()) {
                                        val trimmedFac = faculty.trim()
                                        if (trimmedFac.startsWith("(") && trimmedFac.endsWith(")")) {
                                            "${courseName.trim()} $trimmedFac"
                                        } else {
                                            "${courseName.trim()} ($trimmedFac)"
                                        }
                                    } else {
                                        courseName.trim()
                                    }
                                    if (isEditing && editingClass != null) {
                                        onUpdateClass(
                                            editingClass,
                                            fullDisplay,
                                            effectiveSlot,
                                            room.ifBlank { editingClass.room },
                                            selectedDayIndex,
                                            selectedAccentIndex,
                                            isRescheduleMode,
                                            reminderMinutes,
                                            reminderNote.trim(),
                                            classType,
                                            meetingLink.trim()
                                        )
                                    } else {
                                        onAddClass(
                                            fullDisplay,
                                            effectiveSlot,
                                            room.ifBlank { "Room TBA" },
                                            selectedAccentIndex,
                                            reminderMinutes,
                                            reminderNote.trim(),
                                            classType,
                                            meetingLink.trim()
                                        )
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (canSubmit) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when {
                                    isEditing && isRescheduleMode -> "Confirm Reschedule"
                                    isEditing -> "Save Changes"
                                    else -> "Save Class to Schedule"
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canSubmit) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Scan Mode
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF0066FF), Color(0xFF0052CC))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DocumentScanner,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Photo in, routine out",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Point at your printed routine or pick a screenshot. Reads securely on your phone using AI OCR.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.95f),
                            lineHeight = 19.sp
                        )
                    }

                    Button(
                        onClick = onScanCamera,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0066FF),
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scan with Camera",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                brush = if (isDark) {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0x280066FF), Color(0x1F70D6FF))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFEFF6FF), Color(0xFFE0F2FE))
                                    )
                                }
                            )
                            .border(
                                width = 1.5.dp,
                                brush = if (isDark) {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0x5560A5FA), Color(0x3338BDF8))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFBAE6FD), Color(0xFF93C5FD))
                                    )
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onChooseGallery() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0x3360A5FA) else Color(0x200066FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF93C5FD) else Color(0xFF0066FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Scan Routine Photo from Gallery",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF93C5FD) else Color(0xFF0066FF)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isDark) Color(0x3338BDF8) else Color(0xFFDBEAFE))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "AI OCR",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Scanning tips",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Tips grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TipChip("Good lighting", Icons.Default.WbSunny, Modifier.weight(1f))
                            TipChip("Flat surface", Icons.Default.Crop, Modifier.weight(1f))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TipChip("All in frame", Icons.Default.RemoveRedEye, Modifier.weight(1f))
                            TipChip("Hold steady", Icons.Default.Check, Modifier.weight(1f))
                        }
                    }

                    OutlinedButton(
                        onClick = { isManualMode = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = Color(0xFF0066FF)
                        )
                    ) {
                        Text(
                            text = "Enter manually instead",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0066FF)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TipChip(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF3B82F6),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ══════════════════════════════════════════════════════════════
// EMPTY STATE COMPONENTS (Onboarding & Empty Day)
// ══════════════════════════════════════════════════════════════

@Composable
fun RoutineOnboardingEmptyCard(
    isDark: Boolean,
    onScanCamera: () -> Unit,
    onChooseGallery: () -> Unit,
    onAddManually: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 4.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Compact Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF3B82F6).copy(alpha = 0.3f), Color(0xFF6366F1).copy(alpha = 0.2f))
                                } else {
                                    listOf(Color(0xFFDBEAFE), Color(0xFFE0E7FF))
                                }
                            )
                        )
                        .border(
                            1.dp,
                            if (isDark) Color(0xFF60A5FA).copy(alpha = 0.4f) else Color(0xFFBFDBFE),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFF93C5FD) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Set Up Your Class Routine",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = (if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)).copy(alpha = if (isDark) 0.2f else 0.12f)
                        ) {
                            Text(
                                text = "Easy Setup",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Scan routine photo to auto-fill or enter manually",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Side-by-Side Dual Smart Scan Cards (Camera & Gallery)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card A: 📸 Scan with Camera
                BentoScanOptionCard(
                    modifier = Modifier.weight(1f),
                    isDark = isDark,
                    icon = Icons.Default.CameraAlt,
                    accentColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                    gradientColors = if (isDark) {
                        listOf(Color(0xFF0C2138), Color(0xFF0F172A))
                    } else {
                        listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE))
                    },
                    borderColor = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.35f) else Color(0xFFBAE6FD),
                    badgeText = "Fastest",
                    title = "Take Photo",
                    subtitle = "Scan printed sheet",
                    onClick = onScanCamera
                )

                // Card B: 🖼️ Upload from Gallery
                BentoScanOptionCard(
                    modifier = Modifier.weight(1f),
                    isDark = isDark,
                    icon = Icons.Default.Image,
                    accentColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                    gradientColors = if (isDark) {
                        listOf(Color(0xFF1E1B4B).copy(alpha = 0.8f), Color(0xFF0F172A))
                    } else {
                        listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF))
                    },
                    borderColor = if (isDark) Color(0xFF818CF8).copy(alpha = 0.35f) else Color(0xFFC7D2FE),
                    badgeText = "Gallery",
                    title = "Upload Photo",
                    subtitle = "From saved images",
                    onClick = onChooseGallery
                )
            }

            // 3. Compact Manual Entry Row
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onAddManually() },
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.1f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Or add classes manually",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Type course codes, room numbers & timings yourself",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoScanOptionCard(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    icon: ImageVector,
    accentColor: Color,
    gradientColors: List<Color>,
    borderColor: Color,
    badgeText: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .background(brush = Brush.linearGradient(colors = gradientColors))
                .padding(12.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = accentColor.copy(alpha = if (isDark) 0.25f else 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = if (isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RoutineDayEmptyCard(
    isDark: Boolean,
    dayName: String,
    nextDayName: String? = null,
    nextDayClassCount: Int = 0,
    nextDayFirstTime: String? = null,
    nextDayFirstCourse: String? = null,
    onJumpToNextDay: (() -> Unit)? = null,
    onAddClass: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x0D000000),
                spotColor = Color(0x0D000000)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF111827) else Color.White
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0x1AFFFFFF) else Color(0x0F000000))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!nextDayName.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0x2610B981) else Color(0x14059669))
                            .border(
                                1.dp,
                                if (isDark) Color(0x3310B981) else Color(0x26059669),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Up next: $nextDayName",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFE8F0FE) else Color(0xFF0F172A)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) Color(0x263B82F6) else Color(0x140066FF)
                            ) {
                                Text(
                                    text = "$nextDayClassCount ${if (nextDayClassCount == 1) "class" else "classes"}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = buildString {
                                if (!nextDayFirstTime.isNullOrBlank()) append("Starts at $nextDayFirstTime")
                                if (!nextDayFirstCourse.isNullOrBlank()) {
                                    if (isNotEmpty()) append(" · ")
                                    append(nextDayFirstCourse)
                                }
                            }.ifEmpty { "Ready for your next class day" },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0x263B82F6) else Color(0x140066FF))
                            .border(
                                1.dp,
                                if (isDark) Color(0x333B82F6) else Color(0x260066FF),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0066FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$dayName is wide open",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE8F0FE) else Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add a makeup or extra class anytime",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                    }
                }
            }

            // Balanced Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)),
                    onClick = onAddClass,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add class",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                        )
                    }
                }

                if (onJumpToNextDay != null && !nextDayName.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0066FF),
                        onClick = onJumpToNextDay,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "View $nextDayName",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineThemedDialog(
    isDark: Boolean,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF131B2E) else Color.White
    val dialogBorder = if (isDark) Color(0xFF24354D) else Color(0xFFE2E8F0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .wrapContentHeight()
                .shadow(
                    elevation = if (isDark) 24.dp else 18.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = iconTint.copy(alpha = if (isDark) 0.25f else 0.15f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = dialogBg,
            border = BorderStroke(1.dp, dialogBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(iconTint.copy(alpha = if (isDark) 0.18f else 0.12f))
                                .border(1.dp, iconTint.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                            )
                            Text(
                                text = subtitle,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = if (isDark) Color(0xFF192339) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, dialogBorder),
                        onClick = onDismiss
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                content()
            }
        }
    }
}

@Composable
private fun ModernSheetInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        isError -> Color(0xFFDC2626)
        isFocused -> accentColor
        isDark -> Color(0xFF24354D)
        else -> Color(0xFFE2E8F0)
    }
    val containerBg = when {
        isFocused && isDark -> Color(0xFF172236)
        isFocused -> Color.White
        isDark -> Color(0xFF131B2E)
        else -> Color.White
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isError) Color(0xFFDC2626) else if (isFocused) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 2.dp)
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = containerBg,
            border = BorderStroke(if (isFocused || isError) 1.5.dp else 1.dp, borderColor),
            shadowElevation = if (isFocused && !isDark) 2.dp else 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isError) Color(0xFFDC2626) else accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = imeAction),
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoutineTabPreview() {
    StudentPortalTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF70D6FF),
                            Color(0xFFC2EFFF),
                            Color(0xFFFFFFFF)
                        )
                    )
                )
        ) {
            RoutineTab(
                uiState = StudentPortalUiState(selectedTab = 0, selectedDayIndex = 3),
                onDaySelected = {},
                onOpenAddClass = {},
                onCloseAddClass = {},
                onAddClass = { _, _, _, _, _, _, _, _ -> },
                onOpenEditClass = { _, _ -> },
                onUpdateClass = { _, _, _, _, _, _, _, _, _, _, _ -> },
                onDeleteSingleClass = { _, _ -> },
                onShowToast = {}
            )
        }
    }
}
