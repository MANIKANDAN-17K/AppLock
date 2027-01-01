package com.manikandan.applock.feature.settings

import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.border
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.manikandan.applock.core.designsystem.biometric.BiometricUtils
import com.manikandan.applock.core.designsystem.theme.LocalAppSemanticColors
import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.engine.lock.LockService
import com.manikandan.applock.feature.auth.AuthViewModel
import com.manikandan.applock.feature.auth.VerifyPinScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
    val semanticColors = LocalAppSemanticColors.current
    val scope = rememberCoroutineScope()

    val isBiometricEnrolled = remember { BiometricUtils.isBiometricEnrolled(context) }
    val biometricReason = remember { BiometricUtils.getBiometricStatusReason(context) }

    val relockPolicy by settingsViewModel.relockPolicy.collectAsState()
    val biometricEnabled by settingsViewModel.biometricEnabled.collectAsState()

    var pendingBiometricState by remember { mutableStateOf<Boolean?>(null) }
    var pendingProtectionOffState by remember { mutableStateOf(false) }
    var showRelockSheet by remember { mutableStateOf(false) }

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

    // ModalBottomSheet for Relock Policy Selection
    val sheetState = rememberModalBottomSheetState()
    if (showRelockSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRelockSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Select Relock Policy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                RelockOptionRow(
                    label = "Immediately",
                    description = "Lock as soon as app leaves foreground",
                    selected = relockPolicy == RelockPolicy.IMMEDIATELY,
                    onSelect = {
                        settingsViewModel.setRelockPolicy(RelockPolicy.IMMEDIATELY)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { showRelockSheet = false }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                RelockOptionRow(
                    label = "After 1 minute",
                    description = "Allow 1 minute grace period after exit",
                    selected = relockPolicy == RelockPolicy.AFTER_1_MIN,
                    onSelect = {
                        settingsViewModel.setRelockPolicy(RelockPolicy.AFTER_1_MIN)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { showRelockSheet = false }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                RelockOptionRow(
                    label = "On screen off",
                    description = "Lock only when device screen turns off",
                    selected = relockPolicy == RelockPolicy.ON_SCREEN_OFF,
                    onSelect = {
                        settingsViewModel.setRelockPolicy(RelockPolicy.ON_SCREEN_OFF)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { showRelockSheet = false }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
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
                        settingsViewModel.setProtectionEnabled(false)
                        isServiceRunning = false
                        pendingProtectionOffState = false
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Group 1: Security Section
            Column {
                Text(
                    text = "Security",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Fingerprint Unlock",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (!isBiometricEnrolled && biometricReason != null) {
                                        biometricReason
                                    } else {
                                        "Use fingerprint sensor to unlock apps"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (!isBiometricEnrolled) semanticColors.warningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = biometricEnabled && isBiometricEnrolled,
                                enabled = isBiometricEnrolled,
                                onCheckedChange = { targetState ->
                                    pendingBiometricState = targetState
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = semanticColors.lockedTint
                                )
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToPinSetup),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Change Security PIN",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Update your 4-6 digit master PIN",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "→",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Group 2: Protection Section
            Column {
                Text(
                    text = "Protection",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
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
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isServiceRunning) "Protection Active" else "Protection Stopped",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isServiceRunning) semanticColors.activeGreen else semanticColors.warningAmber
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
                                            settingsViewModel.setProtectionEnabled(true)
                                            isServiceRunning = true
                                        }
                                    } else {
                                        pendingProtectionOffState = true
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showRelockSheet = true },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Relock Choice",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = when (relockPolicy) {
                                        RelockPolicy.IMMEDIATELY -> "Immediately"
                                        RelockPolicy.AFTER_1_MIN -> "After 1 minute"
                                        RelockPolicy.ON_SCREEN_OFF -> "On screen off"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Group 3: Diagnostics Section
            Column {
                Text(
                    text = "Diagnostics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Usage Access",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Permission to detect open apps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isUsageGranted) semanticColors.activeGreen.copy(alpha = 0.15f) else semanticColors.warningAmber.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (isUsageGranted) "✓ Granted" else "Missing",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isUsageGranted) semanticColors.activeGreen else semanticColors.warningAmber,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Display Over Apps",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Overlay lock screen permission",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isOverlayGranted) semanticColors.activeGreen.copy(alpha = 0.15f) else semanticColors.warningAmber.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (isOverlayGranted) "✓ Granted" else "Missing",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isOverlayGranted) semanticColors.activeGreen else semanticColors.warningAmber,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Battery Optimization",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isIgnoringBatteryOpt) "Unrestricted" else "Optimized",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { openSystemBatterySettings(context) }
                            ) {
                                Text("Open", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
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
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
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
        if (service.service.className == "com.manikandan.applock.engine.lock.LockService") {
            return true
        }
    }
    return false
}

private fun startLockService(context: Context) {
    val intent = Intent().setClassName(context.packageName, "com.manikandan.applock.engine.lock.LockService")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

private fun stopLockService(context: Context) {
    val intent = Intent().setClassName(context.packageName, "com.manikandan.applock.engine.lock.LockService")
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
