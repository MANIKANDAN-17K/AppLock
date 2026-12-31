package com.manikandan.applock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.manikandan.applock.core.designsystem.biometric.BiometricUtils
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
    val isBiometricEnrolled = remember { BiometricUtils.isBiometricEnrolled(context) }
    val biometricReason = remember { BiometricUtils.getBiometricStatusReason(context) }

    val biometricEnabled by settingsViewModel.biometricEnabled.collectAsState()
    var pendingBiometricState by remember { mutableStateOf<Boolean?>(null) }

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

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Biometric Switch Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fingerprint Unlock",
                        style = MaterialTheme.typography.titleMedium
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

            Spacer(modifier = Modifier.height(32.dp))

            Button(onClick = onNavigateToOnboarding) {
                Text(text = "Go to Onboarding")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToAppList) {
                Text(text = "Go to App List")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToPinSetup) {
                Text(text = "Go to PIN Setup")
            }
        }
    }
}
