package com.manikandan.applock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PinSetupScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToAppList: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChangePin: () -> Unit
) {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "PIN Setup Screen",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onNavigateToChangePin) {
                Text(text = "Change PIN")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToOnboarding) {
                Text(text = "Go to Onboarding")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToAppList) {
                Text(text = "Go to App List")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToSettings) {
                Text(text = "Go to Settings")
            }
        }
    }
}
