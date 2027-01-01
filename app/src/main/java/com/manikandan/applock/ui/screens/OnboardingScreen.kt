package com.manikandan.applock.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.manikandan.applock.ui.theme.AppLockTheme
import com.manikandan.applock.ui.theme.LocalAppSemanticColors

private val ShieldLockEmblem: ImageVector
    get() {
        if (_shieldLockEmblem != null) return _shieldLockEmblem!!
        _shieldLockEmblem = ImageVector.Builder(
            name = "ShieldLock",
            defaultWidth = 48.dp,
            defaultHeight = 48.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 1f)
                lineTo(3f, 5f)
                lineTo(3f, 11f)
                curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
                curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f)
                lineTo(21f, 5f)
                lineTo(12f, 1f)
                close()
                moveTo(12f, 7f)
                curveTo(13.1f, 7f, 14f, 7.9f, 14f, 9f)
                lineTo(14f, 10f)
                lineTo(15f, 10f)
                curveTo(15.55f, 10f, 16f, 10.45f, 16f, 11f)
                lineTo(16f, 16f)
                curveTo(16f, 16.55f, 15.55f, 17f, 15f, 17f)
                lineTo(9f, 17f)
                curveTo(8.45f, 17f, 8f, 16.55f, 8f, 16f)
                lineTo(8f, 11f)
                curveTo(8f, 10.45f, 8.45f, 10f, 9f, 10f)
                lineTo(10f, 10f)
                lineTo(10f, 9f)
                curveTo(10f, 7.9f, 10.9f, 7f, 12f, 7f)
                close()
                moveTo(12f, 8.5f)
                curveTo(11.72f, 8.5f, 11.5f, 8.72f, 11.5f, 9f)
                lineTo(11.5f, 10f)
                lineTo(12.5f, 10f)
                lineTo(12.5f, 9f)
                curveTo(12.5f, 8.72f, 12.28f, 8.5f, 12f, 8.5f)
                close()
            }
        }.build()
        return _shieldLockEmblem!!
    }
private var _shieldLockEmblem: ImageVector? = null

@Composable
fun OnboardingScreen(
    onNavigateToAppList: () -> Unit,
    onNavigateToPinSetup: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDebug: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isUsageGranted by remember { mutableStateOf(checkUsageAccess(context)) }
    var isOverlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    fun refreshPermissions() {
        isUsageGranted = checkUsageAccess(context)
        isOverlayGranted = Settings.canDrawOverlays(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Button(
                    onClick = onNavigateToAppList,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Continue to App List",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top shield/lock emblem inside a soft circular container tinted with primary.copy(alpha = 0.14f)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    color = Color.Transparent
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = ShieldLockEmblem,
                        contentDescription = "Shield Lock Emblem",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Concise headline (headlineMedium: 22.sp, SemiBold, onBackground)
            Text(
                text = "Protect Your Privacy",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 2-line subtitle (bodyMedium: 13.sp, onSurfaceVariant)
            Text(
                text = "Lock apps with PIN or Fingerprint. Keep your personal conversations and app data private on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Permission status cards (surfaceVariant, RoundedCornerShape(16.dp), 1.dp outline)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PermissionStatusCard(
                    title = "Usage Access",
                    description = "Required to detect when a protected app is opened.",
                    isGranted = isUsageGranted,
                    onGrantClick = {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                        context.startActivity(intent)
                    }
                )

                PermissionStatusCard(
                    title = "Display Over Other Apps",
                    description = "Required to display the lock screen over protected apps.",
                    isGranted = isOverlayGranted,
                    onGrantClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )

                PermissionStatusCard(
                    title = "PIN & Security",
                    description = "PBKDF2 + KeyStore encrypted PIN protection.",
                    isGranted = true,
                    onGrantClick = onNavigateToPinSetup,
                    grantedLabel = "Configured"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Secondary Options Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = onNavigateToSettings) {
                    Text(text = "Settings", style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = onNavigateToDebug) {
                    Text(text = "Debug Screen", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusCard(
    title: String,
    description: String,
    isGranted: Boolean,
    onGrantClick: () -> Unit,
    grantedLabel: String = "Granted"
) {
    val semanticColors = LocalAppSemanticColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = semanticColors.activeGreen.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✓ $grantedLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = semanticColors.activeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onGrantClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semanticColors.warningAmber,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Grant",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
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

@Preview(name = "Onboarding Screen Preview")
@Composable
fun OnboardingScreenPreview() {
    AppLockTheme {
        OnboardingScreen(
            onNavigateToAppList = {},
            onNavigateToPinSetup = {},
            onNavigateToSettings = {},
            onNavigateToDebug = {}
        )
    }
}
