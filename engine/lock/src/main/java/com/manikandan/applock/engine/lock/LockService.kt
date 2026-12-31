package com.manikandan.applock.engine.lock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.manikandan.applock.domain.CredentialManager
import com.manikandan.applock.domain.ForegroundAppDetector
import com.manikandan.applock.domain.LockedAppsRepository
import com.manikandan.applock.domain.UnlockSessions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LockService : Service() {

    @Inject
    lateinit var detector: ForegroundAppDetector

    @Inject
    lateinit var unlockSessions: UnlockSessions

    @Inject
    lateinit var credentialManager: CredentialManager

    @Inject
    lateinit var lockedAppsRepository: LockedAppsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var lastDetectedPackage: String? = null

    @Volatile
    private var currentLockedPackages: Set<String> = emptySet()

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    Log.d("AppLockDetect", "Screen turned OFF -> onScreenOff() called")
                    unlockSessions.onScreenOff()
                }
                Intent.ACTION_USER_PRESENT, Intent.ACTION_SCREEN_ON -> {
                    Log.d("AppLockDetect", "Screen ON/Unlocked -> re-evaluating last detected app: $lastDetectedPackage")
                    lastDetectedPackage?.let { pkg ->
                        processDetectedPackage(pkg)
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        startServiceForeground()
        registerScreenStateReceiver()
        startDetectionLoop()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (e: Exception) {
            // Ignored if not registered
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startServiceForeground() {
        val channelId = "applock_lock_service_channel"
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "AppLock Protection Service",
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("AppLock Protection Active")
            .setContentText("Monitoring protected applications")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                1001,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1001, notification)
        }
    }

    private fun registerScreenStateReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenStateReceiver, filter)
    }

    private fun startDetectionLoop() {
        serviceScope.launch {
            lockedAppsRepository.lockedPackages.collect { packages ->
                currentLockedPackages = packages
                Log.d("AppLockDetect", "Updated locked packages list: $packages")
            }
        }

        serviceScope.launch {
            detector.foregroundPackage.collect { pkg ->
                if (credentialManager.hasPin()) {
                    processDetectedPackage(pkg)
                } else {
                    Log.d("AppLockDetect", "No PIN set yet. Skipping locking.")
                }
            }
        }
    }

    private fun processDetectedPackage(pkg: String) {
        if (LockScreenActivity.isShowing && pkg == packageName) {
            Log.d("AppLockDetect", "Lock screen is active. Ignoring self-detection: $pkg")
            return
        }

        Log.d("AppLockDetect", "Detected package: $pkg")
        lastDetectedPackage = pkg

        // Call onAppChanged FIRST
        unlockSessions.onAppChanged(pkg)

        if (isPackageLocked(pkg)) {
            if (unlockSessions.needsLock(pkg)) {
                Log.d("AppLockDetect", "Locking package: $pkg -> Launching LockScreenActivity")
                launchLockScreen(pkg)
            } else {
                Log.d("AppLockDetect", "Package $pkg is unlocked by active session.")
            }
        }
    }

    private fun isPackageLocked(pkg: String): Boolean {
        if (pkg == packageName) return false
        return currentLockedPackages.contains(pkg)
    }

    private fun launchLockScreen(pkg: String) {
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("LOCKED_PACKAGE", pkg)
        }
        startActivity(intent)
    }
}
