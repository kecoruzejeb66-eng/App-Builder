package com.hash3.decembermining2026.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.decembermining2026.data.MiningRepository
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.theme.NavyText
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import com.hash3.decembermining2026.ui.theme.SkyBlue
import com.hash3.decembermining2026.ui.theme.White
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    repository: MiningRepository,
    onLoginSuccess: (String, UserProfile) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "December Mining 2026",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalBlue
            );
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isSignUp) "Create your mining account & get $10 bonus!" else "Sign in to continue mining",
                fontSize = 14.sp,
                color = NavyText
            );
            Spacer(modifier = Modifier.height(32.dp))

            if (isSignUp) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                );
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            );
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            );
            Spacer(modifier = Modifier.height(16.dp))

            if (isSignUp) {
                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it },
                    label = { Text("Referral Code (Optional 6-digit)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                );
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                );
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (infoMessage != null) {
                Text(
                    text = infoMessage!!,
                    color = SkyBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                );
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    errorMessage = null
                    infoMessage = null
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill in all required fields"
                        return@Button
                    }
                    loading = true
                    scope.launch {
                        if (isSignUp) {
                            val regResult = repository.registerNewUser(email, password, username, referralCode)
                            loading = false
                            regResult.fold(
                                onSuccess = { msg ->
                                    infoMessage = msg + " Now log in below."
                                    isSignUp = false
                                },
                                onFailure = { err ->
                                    errorMessage = err.localizedMessage ?: "Registration failed"
                                }
                            )
                        } else {
                            val loginResult = repository.loginAndEnsureProfile(email, password, referralCode)
                            loading = false
                            loginResult.fold(
                                onSuccess = { pair ->
                                    onLoginSuccess(pair.first, pair.second)
                                },
                                onFailure = { err ->
                                    errorMessage = err.localizedMessage ?: "Login failed. Please check credentials or confirm email."
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                enabled = !loading
            ) {
                if (loading) {
                    CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
                } else {
                    Text(text = if (isSignUp) "Sign Up" else "Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            };

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = {
                isSignUp = !isSignUp
                errorMessage = null
                infoMessage = null
            }) {
                Text(
                    text = if (isSignUp) "Already have an account? Login" else "Don't have an account? Sign Up",
                    color = SkyBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}