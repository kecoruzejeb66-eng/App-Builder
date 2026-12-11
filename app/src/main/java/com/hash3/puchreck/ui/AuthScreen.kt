package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthScreen(
    busy: Boolean,
    onAuth: (String, String, String, Boolean) -> Unit,
    onReset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var signup by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("demo@puchreck.app") }
    var name by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("password123") }
    var visible by remember { mutableStateOf(false) }
    
    Column(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BlueBackground, Color(0xFF0F172A), BlueSurface)))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(90.dp)
                .background(Brush.linearGradient(listOf(BluePrimary, Color(0xFF60A5FA))), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Groups, null, Modifier.size(48.dp), tint = Color.White)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "puch reck",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            "Your people. Your everyday.",
            Modifier.padding(top = 6.dp, bottom = 32.dp),
            color = BlueTextSecondary
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = BlueSurface),
            shape = RoundedCornerShape(26.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    if (signup) "Join the community" else "Welcome back",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (signup) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 60) name = it },
                        label = { Text("Your name") },
                        singleLine = true,
                        colors = blueTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    supportingText = { if (signup) Text("At least 8 characters", color = BlueTextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                if (visible) "Hide password" else "Show password",
                                tint = Color.White
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onAuth(email, password, name, signup) },
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text(if (signup) "Create account" else "Sign in", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { signup = !signup }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (signup) "Already a member? Sign in" else "New here? Create an account", color = BluePrimary)
                }
                if (!signup) {
                    TextButton(onClick = { onReset(email) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text("Forgot password?", color = BlueTextSecondary)
                    }
                }
            }
        }
    }
}
