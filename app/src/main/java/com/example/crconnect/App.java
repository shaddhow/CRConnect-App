package com.example.crconnect;

import android.app.Application;
import android.util.Log;
import com.example.crconnect.core.security.AppIntegrityGuard;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.AppCheckProviderFactory;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.database.FirebaseDatabase;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (!BuildConfig.DEBUG) {
                AppIntegrityGuard.IntegrityReport report = AppIntegrityGuard.evaluate(this, null);
                if (report.isCompromised()) {
                    Log.w("App", "Integrity warning: " + report.getReasons());
                }
            }

            FirebaseApp.initializeApp(this);
            initFirebaseAppCheck();

            ToastHelper.init(this);
            SessionManager sessionManager = new SessionManager(this);
            SessionManager.applyThemeMode(sessionManager.getThemeMode());

            // Enable offline persistence for Firebase Realtime Database
            try {
                FirebaseDatabase.getInstance("https://crconnect-58521-default-rtdb.firebaseio.com").setPersistenceEnabled(true);
            } catch (Exception e) {
                Log.w("App", "Firebase Database persistence initialization notice: " + e.getMessage());
            }
            // Initialize notification channels
            MyFirebaseMessagingService.createNotificationChannel(this);
            com.example.crconnect.student.notifications.RoutineNotificationHelper.initNotificationChannels(this);
        } catch (Exception e) {
            Log.e("App", "Failed to initialize App settings", e);
        }
    }

    private void initFirebaseAppCheck() {
        try {
            String factoryClass = BuildConfig.DEBUG
                ? "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory"
                : "com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory";
            Class<?> clazz = Class.forName(factoryClass);
            AppCheckProviderFactory factory = (AppCheckProviderFactory) clazz.getMethod("getInstance").invoke(null);
            if (factory != null) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory);
            }
        } catch (Exception e) {
            Log.w("App", "AppCheck initialization skipped: " + e.getMessage());
        }
    }
}
