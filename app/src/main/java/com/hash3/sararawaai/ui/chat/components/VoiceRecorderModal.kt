package com.hash3.sararawaai.ui.chat.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.sararawaai.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun VoiceRecorderModal(
    isDarkMode: Boolean,
    onCancel: () -> Unit,
    onFinish: (String) -> Unit
) {
    var seconds by remember { mutableIntStateOf(0) }
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val formatTimer = String.format("%02d:%02d", seconds / 60, seconds % 60)
    val cardBg = if (isDarkMode) DarkCard else LightCard
    val textColor = if (isDarkMode) DarkText else LightText

    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {},
        containerColor = cardBg,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Listening...", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .scale(scale)
                        .background(AccentPrimary.copy(alpha = 0.2f), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(AccentPrimary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(formatTimer, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentSecondary)
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = ErrorRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel", color = ErrorRed)
                    }

                    Button(
                        onClick = {
                            onFinish("Describe the architecture of quantum computing in simple terms.")
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Icon(Icons.Default.Done, contentDescription = "Finish", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Voice", color = Color.White)
                    }
                }
            }
        }
    )
}
