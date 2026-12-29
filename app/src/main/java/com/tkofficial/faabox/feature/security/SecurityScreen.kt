package com.tkofficial.faabox.feature.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.security.PinSecurity
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@Composable
fun SecurityScreen(
    pinEnabled: Boolean,
    onBack: () -> Unit,
    onSetPin: (String) -> Unit,
    onRemovePin: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val mismatchText = stringResource(R.string.security_pin_mismatch)
    val savedText = stringResource(R.string.security_pin_saved)
    val removedText = stringResource(R.string.security_pin_removed)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = palette.textPrimary)
            }
            Text(
                text = stringResource(R.string.security_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GlassPanel(contentPadding = PaddingValues(18.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent)
                        Text(
                            text = stringResource(R.string.security_pin_toggle),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                    Text(stringResource(R.string.security_pin_desc), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

                    OutlinedTextField(
                        value = pin1,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin1 = it },
                        label = { Text(stringResource(R.string.security_enter_pin)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pin2,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin2 = it },
                        label = { Text(stringResource(R.string.security_confirm_pin)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    statusMsg?.let {
                        Text(it, style = MaterialTheme.typography.labelMedium, color = palette.accent)
                    }

                    Button(
                        onClick = {
                            if (pin1.length == 4 && pin1 == pin2) {
                                onSetPin(pin1)
                                pin1 = ""
                                pin2 = ""
                                statusMsg = savedText
                            } else {
                                statusMsg = mismatchText
                            }
                        },
                        enabled = pin1.length == 4 && pin2.length == 4,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        )
                    ) {
                        Text(stringResource(if (pinEnabled) R.string.security_change_pin else R.string.security_set_pin))
                    }

                    if (pinEnabled) {
                        OutlinedButton(
                            onClick = {
                                onRemovePin()
                                statusMsg = removedText
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.6f))
                        ) {
                            Text(stringResource(R.string.security_remove_pin), color = palette.danger)
                        }
                    }

                    Text(
                        text = stringResource(R.string.security_local_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun PinLockOverlay(
    pinHash: String,
    pinSalt: String,
    onUnlocked: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(contentPadding = PaddingValues(24.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.accent.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent, modifier = Modifier.size(32.dp))
                    }
                }
                Text(
                    text = stringResource(R.string.security_lock_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            input = it
                            showError = false
                        }
                    },
                    singleLine = true,
                    placeholder = { Text("••••") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text(stringResource(R.string.security_wrong_pin), color = palette.danger, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        if (PinSecurity.verifyPin(input, pinSalt, pinHash)) {
                            onUnlocked()
                        } else {
                            showError = true
                            input = ""
                        }
                    },
                    enabled = input.length == 4,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    )
                ) {
                    Text(stringResource(R.string.action_unlock))
                }

                val ctx = androidx.compose.ui.platform.LocalContext.current
                val lockTitle = stringResource(R.string.security_lock_title)
                val cancelText = stringResource(R.string.action_cancel)
                val fragActivity = ctx.let {
                    var c: android.content.Context? = it
                    while (c is android.content.ContextWrapper && c !is androidx.fragment.app.FragmentActivity) {
                        c = c.baseContext
                    }
                    c as? androidx.fragment.app.FragmentActivity
                }
                val canBiometric = remember(ctx) {
                    runCatching {
                        androidx.biometric.BiometricManager.from(ctx)
                            .canAuthenticate(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                            androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
                    }.getOrDefault(false)
                }
                if (canBiometric && fragActivity != null) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val executor = androidx.core.content.ContextCompat.getMainExecutor(ctx)
                                val prompt = androidx.biometric.BiometricPrompt(
                                    fragActivity,
                                    executor,
                                    object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                                        override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                                            onUnlocked()
                                        }

                                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                            showError = false
                                        }
                                    }
                                )
                                val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                                    .setTitle("FaaBox")
                                    .setSubtitle(lockTitle)
                                    .setNegativeButtonText(cancelText)
                                    .build()
                                prompt.authenticate(info)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.security_biometric_button), color = palette.accent)
                    }
                }
            }
        }
    }
}
