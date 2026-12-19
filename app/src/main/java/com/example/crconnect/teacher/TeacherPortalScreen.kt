package com.example.crconnect.teacher

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.crconnect.CustomToast
import com.example.crconnect.SessionManager
import com.example.crconnect.student.AppUpdateDialog
import com.example.crconnect.student.ProfileCropDialog
import com.example.crconnect.student.SecuritySettingsDialog
import com.example.crconnect.student.StudentPortalUiState
import com.example.crconnect.student.TopHeader
import com.example.crconnect.student.UserProfileModel
import com.example.crconnect.student.getPortalGradient
import kotlinx.coroutines.launch

@Composable
fun TeacherPortalScreen(
    activity: FragmentActivity,
    viewModel: TeacherPortalViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var isManageSectionsOpen by remember { mutableStateOf(false) }
    var isAuditLogsOpen by remember { mutableStateOf(false) }
    var isSecurityDialogOpen by remember { mutableStateOf(false) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val picked = res.data?.data
        if (picked != null) {
            pendingCropUri = picked
        }
    }

    val launchProfilePhotoPicker = {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        imagePickerLauncher.launch(Intent.createChooser(intent, "Select Profile Photo"))
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            CustomToast.show(context, msg)
            viewModel.clearToast()
        }
    }

    var isNavVisible by remember { mutableStateOf(true) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < -12f && isNavVisible) {
                    isNavVisible = false
                } else if (delta > 12f && !isNavVisible) {
                    isNavVisible = true
                }
                return Offset.Zero
            }
        }
    }
    val navOffsetY by animateFloatAsState(
        targetValue = if (isNavVisible) 0f else 180f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "TeacherNavHideAnimation"
    )

    val systemDark = isSystemInDarkTheme()
    val isDark = when (uiState.themeMode) {
        SessionManager.THEME_LIGHT -> false
        SessionManager.THEME_DARK -> true
        else -> systemDark
    }
    val portalGradient = getPortalGradient(isDark)

    // Safe Back Navigation (Fixes legacy instant-logout bug!):
    // 1. Close drawer if open
    // 2. Return to Home tab (0) if on another tab
    // 3. Otherwise let system minimize/close naturally without logging out
    BackHandler(enabled = drawerState.isOpen || uiState.selectedTab != 0) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else if (uiState.selectedTab != 0) {
            isNavVisible = true
            viewModel.selectTab(0)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = portalGradient)
    ) {
        if (!isDark) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 70.dp, y = (-50).dp)
                    .size(260.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x280284C7), Color(0x1038BDF8), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-85).dp, y = (-60).dp)
                    .size(240.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x200066FF), Color(0x0C38BDF8), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
            )
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color(0x660F172A),
            drawerContent = {
                TeacherPortalDrawerContent(
                    profile = uiState.profile,
                    selectedTab = uiState.selectedTab,
                    isElectionLive = uiState.isGateOpen,
                    currentThemeMode = uiState.themeMode,
                    onSelectTab = { tab ->
                        coroutineScope.launch { drawerState.close() }
                        isNavVisible = true
                        viewModel.selectTab(tab)
                    },
                    onExportPdf = {
                        coroutineScope.launch { drawerState.close() }
                        viewModel.exportOfficialElectionPdf(activity)
                    },
                    onOpenAuditLogs = {
                        coroutineScope.launch { drawerState.close() }
                        isAuditLogsOpen = true
                    },
                    onOpenSecurity = {
                        coroutineScope.launch { drawerState.close() }
                        isSecurityDialogOpen = true
                    },
                    onThemeModeSelected = { mode ->
                        viewModel.setThemeMode(context, mode)
                    },
                    onSignOut = {
                        coroutineScope.launch { drawerState.close() }
                        onSignOut()
                    }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    Column {
                        TopHeader(
                            title = uiState.profile.name.ifBlank { "Teacher" },
                            name = uiState.profile.name,
                            department = uiState.profile.department,
                            initials = uiState.profile.initials,
                            profileImageUrl = uiState.profile.profileImageUrl,
                            isProfileTab = uiState.selectedTab == 3,
                            profileTabTitle = "Teacher Profile",
                            roleBadgeLabel = "ADMIN",
                            unreadNotificationCount = 0,
                            onMenuClick = { coroutineScope.launch { drawerState.open() } },
                            onAvatarClick = {
                                isNavVisible = true
                                viewModel.selectTab(3)
                            },
                            onNotificationsClick = { isAuditLogsOpen = true },
                            onSignOutClick = onSignOut
                        )
                        if (uiState.selectedTab != 3) {
                            TeacherSectionSwitcherStrip(
                                assignedSections = uiState.profile.assignedSections,
                                activeSection = uiState.profile.activeSection,
                                assignedIntakes = uiState.profile.assignedIntakes,
                                onSelectSection = { sec -> viewModel.switchActiveSection(context, sec) },
                                onOpenManageSections = { isManageSectionsOpen = true }
                            )
                        }
                    }
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(nestedScrollConnection)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = paddingValues.calculateTopPadding())
                    ) {
                        Crossfade(
                            targetState = uiState.selectedTab,
                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                            label = "TeacherTabCrossfade"
                        ) { tabIndex ->
                            when (tabIndex) {
                                0 -> TeacherHomeTab(
                                    uiState = uiState,
                                    onNavigateToTab = { t ->
                                        isNavVisible = true
                                        viewModel.selectTab(t)
                                    },
                                    onOpenManageSections = { isManageSectionsOpen = true },
                                    onPostNotice = { title, body, cat, pin ->
                                        viewModel.postSectionNotice(title, body, cat, pin)
                                    },
                                    onTogglePinNotice = { viewModel.togglePinNotice(it) },
                                    onDeleteNotice = { viewModel.deleteSectionNotice(it) },
                                    onSelectRoutineDay = { viewModel.selectRoutineDay(it) },
                                    onSaveOrUpdateClass = { id, day, course, room, start, end, notify ->
                                        viewModel.saveOrUpdateSectionClass(id, day, course, room, start, end, notify)
                                    },
                                    onToggleCancelClass = { viewModel.toggleCancelSectionClassToday(it) },
                                    onDeleteClass = { viewModel.deleteSectionClass(it) }
                                )

                                1 -> TeacherElectionTab(
                                    uiState = uiState,
                                    onToggleGate = { viewModel.setVotingGateOpen(it) },
                                    onAdjustTimerMs = { viewModel.adjustElectionTimer(it) },
                                    onTogglePauseResume = { viewModel.togglePauseResumeVoting() },
                                    onEndVotingNow = { viewModel.endVotingNow() },
                                    onAddCandidate = { name, man -> viewModel.addCandidate(name, man) },
                                    onUpdateCandidate = { id, name, man -> viewModel.updateCandidate(id, name, man) },
                                    onDeleteCandidate = { viewModel.deleteCandidate(it) },
                                    onDebugTestVote = { viewModel.debugAddTestVote(it) },
                                    onPromoteWinnerToCr = { viewModel.promoteCandidateToCr(it) },
                                    onStartRunOff = { viewModel.startRunOffElection() },
                                    onResetElection = { viewModel.resetAllElectionData() },
                                    onExportPdf = { viewModel.exportOfficialElectionPdf(activity) }
                                )

                                2 -> TeacherStudentsTab(
                                    uiState = uiState,
                                    onSearchQueryChange = { viewModel.setStudentSearchQuery(it) },
                                    onFilterChange = { viewModel.setStudentFilter(it) },
                                    onRefreshStudents = { viewModel.refreshSectionStudents() },
                                    onOpenManageSections = { isManageSectionsOpen = true },
                                    onToggleStudentCr = { viewModel.toggleStudentCrStatus(it) },
                                    onResetStudentVote = { viewModel.resetSingleStudentVote(it) },
                                    onRemoveStudentFromSection = { viewModel.removeStudentFromSection(it) },
                                    onShowToast = { viewModel.showToast(it) }
                                )

                                else -> TeacherProfileTab(
                                    uiState = uiState,
                                    onPickProfilePhoto = launchProfilePhotoPicker,
                                    onSaveProfileDetails = { name, id, dept ->
                                        viewModel.updateTeacherProfileDetails(context, name, id, dept)
                                    },
                                    onOpenManageSections = { isManageSectionsOpen = true },
                                    onReleaseActiveSection = { viewModel.releaseActiveSection(context) },
                                    onSelectThemeMode = { mode -> viewModel.setThemeMode(context, mode) },
                                    onOpenSecurity = { isSecurityDialogOpen = true },
                                    onOpenAuditLogs = { isAuditLogsOpen = true },
                                    onCheckUpdates = { viewModel.checkForAppUpdates(context, forceCheck = true) },
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }

                    TeacherExpandableBottomNavigation(
                        selectedTab = uiState.selectedTab,
                        isElectionLive = uiState.isGateOpen,
                        onTabSelected = { tab -> viewModel.selectTab(tab) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer { translationY = navOffsetY }
                    )
                }
            }
        }
    }

    if (isManageSectionsOpen) {
        ManageTeacherSectionsDialog(
            initialSections = uiState.profile.assignedSections,
            initialIntakes = uiState.profile.assignedIntakes,
            onDismiss = { isManageSectionsOpen = false },
            onSave = { secs, intakes ->
                viewModel.saveAssignedSectionsAndIntakes(context, secs, intakes)
                isManageSectionsOpen = false
            }
        )
    }

    if (isAuditLogsOpen) {
        TeacherAuditLogDialog(
            logs = uiState.auditLogs,
            activeSection = uiState.profile.activeSection,
            onDismiss = { isAuditLogsOpen = false }
        )
    }

    if (isSecurityDialogOpen) {
        SecuritySettingsDialog(
            profile = UserProfileModel(
                name = uiState.profile.name,
                email = uiState.profile.email,
                studentId = uiState.profile.teacherId,
                section = uiState.profile.activeSection.ifBlank { "--" },
                intake = uiState.profile.assignedIntakes.ifBlank { "--" },
                department = uiState.profile.department,
                initials = uiState.profile.initials,
                profileImageUrl = uiState.profile.profileImageUrl
            ),
            onDismiss = { isSecurityDialogOpen = false },
            onResetPassword = { viewModel.sendPasswordResetEmail() },
            onShowToast = { viewModel.showToast(it) }
        )
    }

    pendingCropUri?.let { uri ->
        ProfileCropDialog(
            context = context,
            imageUri = uri,
            onDismiss = { pendingCropUri = null },
            onCropSuccess = { cropped ->
                pendingCropUri = null
                viewModel.updateTeacherProfilePhoto(context, cropped)
            }
        )
    }

    if (uiState.isUpdateAvailable) {
        AppUpdateDialog(
            uiState = StudentPortalUiState(
                isUpdateAvailable = uiState.isUpdateAvailable,
                isForceUpdate = uiState.isForceUpdate,
                latestVersionName = uiState.latestVersionName,
                releaseNotes = uiState.releaseNotes,
                apkDownloadUrl = uiState.apkDownloadUrl,
                updateUrl = uiState.updateUrl,
                isDownloadingApk = uiState.isDownloadingApk,
                downloadProgress = uiState.downloadProgress,
                downloadedMb = uiState.downloadedMb,
                totalMb = uiState.totalMb,
                downloadedApkFile = uiState.downloadedApkFile,
                updateErrorMessage = uiState.updateErrorMessage
            ),
            onDismiss = { viewModel.dismissUpdateDialog() },
            onDownloadAndInstall = { viewModel.downloadAndInstallUpdate(context) }
        )
    }
}
