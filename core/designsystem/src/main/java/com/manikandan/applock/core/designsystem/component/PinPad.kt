package com.manikandan.applock.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manikandan.applock.core.designsystem.theme.PinDigitTextStyle

@Composable
fun PinPad(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isError: Boolean = false,
    isEnabled: Boolean = true,
    maxDigits: Int = 6,
    onPinSubmitted: (CharArray) -> Unit
) {
    var pinString by remember { mutableStateOf("") }
    var localError by remember(isError) { mutableStateOf(isError) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top/Upper-Middle Section (App Locked Header, Subtitle, and PIN Dots)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (localError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // PIN Dots Indicator (4 to maxDigits)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayCount = maxOf(4, maxDigits)
                for (i in 0 until displayCount) {
                    val isFilled = i < pinString.length
                    val dotColor = when {
                        localError -> MaterialTheme.colorScheme.error
                        isFilled -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(
                                width = 1.dp,
                                color = if (isFilled || localError) dotColor else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Bottom Section (3x4 Keypad Grid anchored near bottom)
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("CLEAR", "0", "OK")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (row in keys) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (key in row) {
                        PinKeyButton(
                            text = key,
                            isEnabled = isEnabled,
                            isSubmitEnabled = isEnabled && pinString.length in 4..maxDigits,
                            onClick = {
                                if (!isEnabled) return@PinKeyButton

                                // Immediately clear red error dots when user resumes typing
                                if (localError) {
                                    localError = false
                                }

                                when (key) {
                                    "CLEAR" -> {
                                        if (pinString.isNotEmpty()) {
                                            pinString = pinString.dropLast(1)
                                        }
                                    }
                                    "OK" -> {
                                        if (pinString.length in 4..maxDigits) {
                                            val submittedArray = pinString.toCharArray()
                                            pinString = ""
                                            onPinSubmitted(submittedArray)
                                        }
                                    }
                                    else -> {
                                        if (pinString.length < maxDigits) {
                                            pinString += key
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    text: String,
    isEnabled: Boolean,
    isSubmitEnabled: Boolean,
    onClick: () -> Unit
) {
    val buttonSize = 72.dp

    val isClickable = when (text) {
        "OK" -> isSubmitEnabled
        else -> isEnabled
    }

    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(
                when (text) {
                    "OK" -> if (isSubmitEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    "CLEAR" -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface
                }
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = CircleShape
            )
            .clickable(enabled = isClickable, onClick = onClick)
            .semantics {
                contentDescription = when (text) {
                    "CLEAR" -> "Backspace digit"
                    "OK" -> "Confirm PIN"
                    else -> "Keypad digit $text"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (text) {
            "CLEAR" -> {
                Text(
                    text = "⌫",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            "OK" -> {
                Text(
                    text = "✓",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSubmitEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
            else -> {
                Text(
                    text = text,
                    style = PinDigitTextStyle,
                    color = if (isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}
