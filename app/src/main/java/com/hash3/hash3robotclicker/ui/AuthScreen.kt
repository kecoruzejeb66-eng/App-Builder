package com.hash3.hash3robotclicker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hash3.hash3robotclicker.data.Hash3Database
import com.hash3.hash3robotclicker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(onLoggedIn: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegistering by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isRegistering) "Create Hash3 Account" else "Hash3 Robot Clicker Login",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = TextGray) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanHighlight,
                        unfocusedBorderColor = TextGray,
                        focusedLabelColor = CyanHighlight,
                        unfocusedTextColor = TextWhite,
                        focusedTextColor = TextWhite
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = TextGray) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanHighlight,
                        unfocusedBorderColor = TextGray,
                        focusedLabelColor = CyanHighlight,
                        unfocusedTextColor = TextWhite,
                        focusedTextColor = TextWhite
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))

                if (isLoading) {
                    CircularProgressIndicator(color = CyanHighlight)
                } else {
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                message = "Please enter email and password"
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    if (isRegistering) {
                                        val res = Hash3Database.register(email, password)
                                        val msg = if (res.has("message") && !res.get("message").isJsonNull) res.get("message").asString
                                        else if (res.has("error") && !res.get("error").isJsonNull) res.get("error").asString
                                        else "Registration initiated. Please verify your email."
                                        message = msg
                                        isLoading = false
                                    } else {
                                        val res = Hash3Database.login(email, password)
                                        isLoading = false
                                        val token = if (res.has("token") && !res.get("token").isJsonNull) res.get("token").asString else null
                                        if (token != null) {
                                            onLoggedIn(token)
                                        } else {
                                            val err = if (res.has("error") && !res.get("error").isJsonNull) res.get("error").asString else "Login failed"
                                            message = err
                                        }
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    message = e.localizedMessage ?: "Network error"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text(if (isRegistering) "Register" else "Sign In", color = TextWhite)
                    }

                    TextButton(onClick = { isRegistering = !isRegistering }) {
                        Text(
                            text = if (isRegistering) "Already have an account? Sign In" else "Need an account? Register",
                            color = CyanHighlight
                        )
                    }
                }

                message?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, color = CyanHighlight, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
