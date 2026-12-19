package com.example.crconnect

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.example.crconnect.student.StudentPortalTheme
import com.example.crconnect.student.notifications.NotificationPermissionHelper
import com.example.crconnect.student.notifications.RoutineNotificationHelper
import com.example.crconnect.teacher.TeacherPortalScreen
import com.example.crconnect.teacher.TeacherPortalViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.Executor

class TeacherDashboardActivity : FragmentActivity() {

    private val viewModel: TeacherPortalViewModel by viewModels()

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            RoutineNotificationHelper.initNotificationChannels(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val sessionManager = SessionManager(this)
        SessionManager.applyThemeMode(sessionManager.teacherThemeMode)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        if (!sessionManager.isLoggedIn) {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        val role = sessionManager.userRole.orEmpty()
        if (!role.contains("Teacher", ignoreCase = true) && !role.contains("Admin", ignoreCase = true)) {
            val intent = Intent(this, StudentDashboardActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (sessionManager.isBiometricLockEnabled) {
            authenticateWithBiometrics()
        } else {
            loadTeacherPortal()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyTargetTabFromIntent(intent)
    }

    private fun applyTargetTabFromIntent(intent: Intent?) {
        if (intent == null || !intent.hasExtra("EXTRA_TARGET_TAB")) return
        val target = intent.getIntExtra("EXTRA_TARGET_TAB", 0)
        val tab = when (target) {
            R.id.nav_teacher_stats, R.id.nav_teacher_control, R.id.nav_teacher_candidates, R.id.nav_teacher_pdf, 1 -> 1
            2 -> 2
            R.id.nav_teacher_logout, 3, 4 -> 3
            else -> 0
        }
        viewModel.selectTab(tab)
    }

    private fun authenticateWithBiometrics() {
        val executor: Executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                loadTeacherPortal()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_NO_BIOMETRICS,
                    BiometricPrompt.ERROR_HW_NOT_PRESENT,
                    BiometricPrompt.ERROR_HW_UNAVAILABLE -> {
                        SessionManager(this@TeacherDashboardActivity).setBiometricLockEnabled(false)
                        CustomToast.show(this@TeacherDashboardActivity, "Biometric unavailable; lock disabled.")
                        loadTeacherPortal()
                    }
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> finish()
                    else -> {
                        CustomToast.show(this@TeacherDashboardActivity, "Authentication failed: $errString")
                        finish()
                    }
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                CustomToast.show(this@TeacherDashboardActivity, "Fingerprint not recognized. Try again.")
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("CRConnect Admin Lock")
            .setSubtitle("Authenticate to access Teacher Portal")
            .setNegativeButtonText("Cancel")
            .build()

        prompt.authenticate(promptInfo)
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!NotificationPermissionHelper.hasNotificationPermission(this)) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                RoutineNotificationHelper.initNotificationChannels(this)
            }
        } else {
            RoutineNotificationHelper.initNotificationChannels(this)
        }
    }

    private fun loadTeacherPortal() {
        viewModel.initSession(this)
        applyTargetTabFromIntent(intent)
        checkAndRequestNotificationPermission()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                SessionManager.THEME_LIGHT -> false
                SessionManager.THEME_DARK -> true
                else -> systemDark
            }

            val insetsController = remember(window) {
                WindowCompat.getInsetsController(window, window.decorView)
            }
            SideEffect {
                insetsController.isAppearanceLightStatusBars = !isDarkTheme
                insetsController.isAppearanceLightNavigationBars = !isDarkTheme
            }

            StudentPortalTheme(darkTheme = isDarkTheme) {
                TeacherPortalScreen(
                    activity = this@TeacherDashboardActivity,
                    viewModel = viewModel,
                    onSignOut = {
                        val sheet = LogoutBottomSheet.newInstance(
                            "Confirm Logout",
                            "Are you sure you want to log out of Teacher Portal?",
                            "Logout"
                        ) {
                            viewModel.cleanupForLogout()
                            SessionManager(this@TeacherDashboardActivity).logoutUser()
                            FirebaseAuth.getInstance().signOut()
                            val loginIntent = Intent(this@TeacherDashboardActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(loginIntent)
                            finish()
                        }
                        sheet.showAllowingStateLoss(supportFragmentManager, LogoutBottomSheet.TAG)
                    }
                )
            }
        }
    }
}
