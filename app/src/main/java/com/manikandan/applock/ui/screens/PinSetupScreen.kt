package com.manikandan.applock.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manikandan.applock.R
import com.manikandan.applock.ui.theme.AppLockTheme
import com.manikandan.applock.ui.theme.PinDigitTextStyle
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PinSetupScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToAppList: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChangePin: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var pinInput by remember { mutableStateOf("") }
    var firstPinAttempt by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorTrigger by remember { mutableIntStateOf(0) }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError, errorTrigger) {
        if (isError) {
            for (i in 0..2) {
                shakeOffset.animateTo(16f, animationSpec = tween(45))
                shakeOffset.animateTo(-16f, animationSpec = tween(45))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(45))
            delay(205L)
            pinInput = ""
            firstPinAttempt = ""
            isError = false
            step = 1
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val headerTitle = when (step) {
        1 -> stringResource(id = R.string.create_pin_title)
        else -> stringResource(id = R.string.confirm_pin_title)
    }

    val instructionText = when {
        isError -> stringResource(id = R.string.pin_mismatch_error)
        step == 1 -> stringResource(id = R.string.enter_pin_instruction)
        else -> stringResource(id = R.string.reenter_pin_instruction)
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Dynamic Header (headlineMedium: 22.sp, SemiBold, onBackground)
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Muted Instruction Line (bodyMedium: 13.sp, onSurfaceVariant / error)
                Text(
                    text = instructionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Centered PIN Indicator Dots (14.dp circles)
                Row(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val maxDots = 6
                    for (i in 0 until maxDots) {
                        val isFilled = i < pinInput.length
                        val dotColor = when {
                            isError -> MaterialTheme.colorScheme.error
                            isFilled -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }

                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    width = 1.dp,
                                    color = if (isFilled || isError) dotColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            // 3x4 Keypad with 68.dp circular/squircle buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                val keyPadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("CLEAR", "0", "OK")
                )

                for (row in keyPadRows) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (key in row) {
                            PinKeyPadButton(
                                text = key,
                                isSubmitEnabled = !isError && pinInput.length in 4..6,
                                onClick = {
                                    if (isError) {
                                        isError = false
                                        pinInput = ""
                                        firstPinAttempt = ""
                                        step = 1
                                    }
                                    when (key) {
                                        "CLEAR" -> {
                                            if (pinInput.isNotEmpty()) {
                                                pinInput = pinInput.dropLast(1)
                                            }
                                        }
                                        "OK" -> {
                                            if (pinInput.length in 4..6) {
                                                if (step == 1) {
                                                    firstPinAttempt = pinInput
                                                    pinInput = ""
                                                    step = 2
                                                } else {
                                                    if (firstPinAttempt == pinInput) {
                                                        onNavigateToChangePin()
                                                    } else {
                                                        isError = true
                                                        errorTrigger++
                                                    }
                                                }
                                            }
                                        }
                                        else -> {
                                            if (pinInput.length < 6) {
                                                pinInput += key
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Navigation Actions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onNavigateToChangePin,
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
                        text = stringResource(id = R.string.change_pin),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = onNavigateToOnboarding) {
                        Text(text = "Onboarding", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = onNavigateToAppList) {
                        Text(text = "App List", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = onNavigateToSettings) {
                        Text(text = "Settings", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeyPadButton(
    text: String,
    isSubmitEnabled: Boolean,
    onClick: () -> Unit
) {
    val buttonSize = 68.dp
    val backspaceDesc = stringResource(id = R.string.backspace_content_description)
    val submitDesc = stringResource(id = R.string.submit_pin_content_description)

    val isClickable = when (text) {
        "OK" -> isSubmitEnabled
        else -> true
    }

    Surface(
        modifier = Modifier
            .size(buttonSize)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = isClickable, onClick = onClick)
            .semantics {
                contentDescription = when (text) {
                    "CLEAR" -> backspaceDesc
                    "OK" -> submitDesc
                    else -> "Keypad digit $text"
                }
            },
        shape = RoundedCornerShape(20.dp),
        color = when (text) {
            "OK" -> if (isSubmitEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            "CLEAR" -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surface
        },
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (text) {
                "CLEAR" -> {
                    Text(
                        text = "⌫",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                "OK" -> {
                    Text(
                        text = "✓",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 22.sp,
                        color = if (isSubmitEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                else -> {
                    Text(
                        text = text,
                        style = PinDigitTextStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Preview(name = "PIN Setup Screen Preview")
@Composable
fun PinSetupScreenPreview() {
    AppLockTheme {
        PinSetupScreen(
            onNavigateToOnboarding = {},
            onNavigateToAppList = {},
            onNavigateToSettings = {},
            onNavigateToChangePin = {}
        )
    }
}
