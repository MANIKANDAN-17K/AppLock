package com.manikandan.applock.engine.lock

import android.app.AppOpsManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.manikandan.applock.domain.CredentialManager
import com.manikandan.applock.domain.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject
    lateinit var credentialManager: CredentialManager

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("AppLockBoot", "BootCompletedReceiver received action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.Default).launch {
                try {
                    val protectionEnabled = settingsRepository.protectionEnabled.first()
                    val hasPin = credentialManager.hasPin()
                    val isUsageGranted = checkUsageAccess(context)
                    val isOverlayGranted = Settings.canDrawOverlays(context)

                    Log.d("AppLockBoot", "Protection: $protectionEnabled, HasPin: $hasPin, Usage: $isUsageGranted, Overlay: $isOverlayGranted")

                    if (protectionEnabled && hasPin) {
                        if (isUsageGranted && isOverlayGranted) {
                            tryStartLockService(context)
                        } else {
                            Log.w("AppLockBoot", "Permissions missing on boot. Showing notification.")
                            showPermissionWarningNotification(context)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AppLockBoot", "Error handling boot restart", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun tryStartLockService(context: Context) {
        val serviceIntent = Intent(context, LockService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            Log.d("AppLockBoot", "LockService started successfully from boot receiver.")
        } catch (e: Throwable) {
            Log.e("AppLockBoot", "Failed to start LockService from boot receiver (Android 15+ FGS restriction)", e)
            showPermissionWarningNotification(context)
        }
    }

    private fun showPermissionWarningNotification(context: Context) {
        val channelId = "applock_boot_warning_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "AppLock System Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Launch MainActivity on tap
        val mainActivityClass = Class.forName("com.manikandan.applock.MainActivity")
        val contentIntent = Intent(context, mainActivityClass).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("AppLock Protection Inactive")
            .setContentText("Tap to open AppLock and restore protection.")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(1002, notification)
    }

    private fun checkUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
