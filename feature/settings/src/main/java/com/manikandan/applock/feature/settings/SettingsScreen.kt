package com.manikandan.applock.feature.settings

import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.manikandan.applock.core.designsystem.biometric.BiometricUtils
import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.engine.lock.LockService
import com.manikandan.applock.feature.auth.AuthViewModel
import com.manikandan.applock.feature.auth.VerifyPinScreen

@Composable
fun SettingsScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToAppList: () -> Unit,
    onNavigateToPinSetup: () -> Unit,
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isBiometricEnrolled = remember { BiometricUtils.isBiometricEnrolled(context) }
    val biometricReason = remember { BiometricUtils.getBiometricStatusReason(context) }

    val relockPolicy by settingsViewModel.relockPolicy.collectAsState()
    val biometricEnabled by settingsViewModel.biometricEnabled.collectAsState()

    var pendingBiometricState by remember { mutableStateOf<Boolean?>(null) }
    var pendingProtectionOffState by remember { mutableStateOf(false) }

    var isUsageGranted by remember { mutableStateOf(checkUsageAccessPermission(context)) }
    var isOverlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var hasPin by remember { mutableStateOf(false) }
    var isServiceRunning by remember { mutableStateOf(isLockServiceRunning(context)) }
    var isIgnoringBatteryOpt by remember { mutableStateOf(checkBatteryOptimization(context)) }

    fun refreshState() {
        isUsageGranted = checkUsageAccessPermission(context)
        isOverlayGranted = Settings.canDrawOverlays(context)
        isServiceRunning = isLockServiceRunning(context)
        isIgnoringBatteryOpt = checkBatteryOptimization(context)
    }

    LaunchedEffect(Unit) {
        hasPin = settingsViewModel.hasPin()
        refreshState()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // PIN Confirmation Dialog for Biometric Toggle
    if (pendingBiometricState != null) {
        Dialog(onDismissRequest = { pendingBiometricState = null }) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp
            ) {
                VerifyPinScreen(
                    viewModel = authViewModel,
                    title = "Confirm PIN",
                    onPinVerified = {
                        val target = pendingBiometricState
                        if (target != null) {
                            settingsViewModel.setBiometricEnabled(target)
                        }
                        pendingBiometricState = null
                    }
                )
            }
        }
    }

    // PIN Confirmation Dialog for Turning Protection OFF
    if (pendingProtectionOffState) {
        Dialog(onDismissRequest = { pendingProtectionOffState = false }) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp
            ) {
                VerifyPinScreen(
                    viewModel = authViewModel,
                    title = "Confirm PIN to Turn Off",
                    onPinVerified = {
                        stopLockService(context)
                        isServiceRunning = false
                        pendingProtectionOffState = false
                    }
                )
            }
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // Section 1: Protection On/Off Switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Lock Protection",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isServiceRunning) "Protection Active" else "Protection Stopped",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isServiceRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }

                        val missingRequirements = getMissingRequirements(hasPin, isUsageGranted, isOverlayGranted)

                        Switch(
                            checked = isServiceRunning,
                            enabled = isServiceRunning || missingRequirements.isEmpty(),
                            onCheckedChange = { targetState ->
                                if (targetState) {
                                    if (missingRequirements.isEmpty()) {
                                        startLockService(context)
                                        isServiceRunning = true
                                    }
                                } else {
                                    pendingProtectionOffState = true
                                }
                            }
                        )
                    }

                    val missingRequirements = getMissingRequirements(hasPin, isUsageGranted, isOverlayGranted)
                    if (missingRequirements.isNotEmpty() && !isServiceRunning) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Missing: ${missingRequirements.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Section 2: Relock Policy
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Relock Choice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    RelockOptionRow(
                        label = "Immediately",
                        description = "Lock as soon as app leaves foreground",
                        selected = relockPolicy == RelockPolicy.IMMEDIATELY,
                        onSelect = { settingsViewModel.setRelockPolicy(RelockPolicy.IMMEDIATELY) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    RelockOptionRow(
                        label = "After 1 minute",
                        description = "Allow 1 minute grace period after exit",
                        selected = relockPolicy == RelockPolicy.AFTER_1_MIN,
                        onSelect = { settingsViewModel.setRelockPolicy(RelockPolicy.AFTER_1_MIN) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    RelockOptionRow(
                        label = "On screen off",
                        description = "Lock only when device screen turns off",
                        selected = relockPolicy == RelockPolicy.ON_SCREEN_OFF,
                        onSelect = { settingsViewModel.setRelockPolicy(RelockPolicy.ON_SCREEN_OFF) }
                    )
                }
            }

            // Section 3: Fingerprint Unlock Switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fingerprint Unlock",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (!isBiometricEnrolled && biometricReason != null) {
                                biometricReason
                            } else {
                                "Use fingerprint sensor to unlock apps"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!isBiometricEnrolled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = biometricEnabled && isBiometricEnrolled,
                        enabled = isBiometricEnrolled,
                        onCheckedChange = { targetState ->
                            pendingBiometricState = targetState
                        }
                    )
                }
            }

            // Section 4: Keep AppLock Running (Battery Optimization)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Keep AppLock Running",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isIgnoringBatteryOpt) {
                            "Battery Status: Unrestricted (Recommended)"
                        } else {
                            "Battery Status: Optimized (May close background service)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isIgnoringBatteryOpt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { openSystemBatterySettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Open System Battery Settings")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Samsung Guide
                    Text(
                        text = "Samsung Devices (Never Sleeping Apps):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1. Open Phone Settings -> Battery and device care.\n" +
                                "2. Tap Battery -> Background usage limits.\n" +
                                "3. Tap Never auto-sleeping apps -> Add AppLock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = onNavigateToOnboarding) {
                    Text(text = "Onboarding")
                }
                Button(onClick = onNavigateToAppList) {
                    Text(text = "App List")
                }
                Button(onClick = onNavigateToPinSetup) {
                    Text(text = "PIN Setup")
                }
            }
        }
    }
}

@Composable
private fun RelockOptionRow(
    label: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun getMissingRequirements(hasPin: Boolean, isUsageGranted: Boolean, isOverlayGranted: Boolean): List<String> {
    val missing = mutableListOf<String>()
    if (!hasPin) missing.add("PIN Setup")
    if (!isUsageGranted) missing.add("Usage Access")
    if (!isOverlayGranted) missing.add("Overlay Permission")
    return missing
}

private fun checkUsageAccessPermission(context: Context): Boolean {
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

private fun isLockServiceRunning(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    @Suppress("DEPRECATION")
    for (service in manager.getRunningServices(Int.MAX_VALUE)) {
        if (LockService::class.java.name == service.service.className) {
            return true
        }
    }
    return false
}

private fun startLockService(context: Context) {
    val intent = Intent(context, LockService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

private fun stopLockService(context: Context) {
    val intent = Intent(context, LockService::class.java)
    context.stopService(intent)
}

private fun checkBatteryOptimization(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}

private fun openSystemBatterySettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        context.startActivity(intent)
    } catch (e: Exception) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}
