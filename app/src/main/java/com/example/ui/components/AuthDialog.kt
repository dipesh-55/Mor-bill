package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun AuthDialog(
    currentUserEmail: String?,
    onDismiss: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onLogout: () -> Unit,
    onManualSync: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showRulesGuide by remember { mutableStateOf(false) }

    if (showRulesGuide) {
        FirebaseRulesHelpDialog(onDismiss = { showRulesGuide = false })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (currentUserEmail != null) "क्लाउड अकाउंट & सिंक" else "क्लाउड लॉगिन / अकाउंट",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DarkNavy
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentUserEmail != null) {
                    Text(
                        text = "वर्तमान में लॉगिन: $currentUserEmail",
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldSuccessDark,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "आपका डेटा दोनों मोबाइलों में ऑटो-सिंक होगा।",
                        fontSize = 12.sp,
                        color = Slate600
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onManualSync()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccessDark),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sync_now_dialog_btn")
                    ) {
                        Text("अभी सिंक करें (Sync Now)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showRulesGuide = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("rules_guide_btn")
                    ) {
                        Text("Firebase Rules गाइड (PERMISSION_DENIED ठीक करें)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoseDanger)
                    }
                    Button(
                        onClick = {
                            onLogout()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("logout_dialog_btn")
                    ) {
                        Text("लॉगआउट करें (Logout)", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "लॉगिन करने के बाद आपका डेटा दुनिया में कहीं भी किसी भी डिवाइस पर ऑटो-सिंक हो जाएगा।",
                        fontSize = 12.sp,
                        color = Slate600
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("Email आईडी") },
                        leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("पासवर्ड") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = RoseDanger,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (email.isBlank() || password.isBlank()) {
                                    errorMessage = "कृपया ईमेल और पासवर्ड दोनों दर्ज करें"
                                } else {
                                    onLogin(email.trim(), password.trim())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("login_submit_btn")
                        ) {
                            Text("Login", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (email.isBlank() || password.length < 6) {
                                    errorMessage = "पासवर्ड कम से कम 6 अक्षरों का होना चाहिए"
                                } else {
                                    onRegister(email.trim(), password.trim())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyInfo),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("register_submit_btn")
                        ) {
                            Text("नया खाता", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { showRulesGuide = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("Firebase Rules गाइड (नियम सेट करें)", fontSize = 11.sp, color = Slate700)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("बंद करें", color = Slate500, fontWeight = FontWeight.Bold)
            }
        }
    )
}
