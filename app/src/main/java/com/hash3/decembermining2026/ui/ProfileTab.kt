package com.hash3.decembermining2026.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.theme.LightCardBg
import com.hash3.decembermining2026.ui.theme.NavyText
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import com.hash3.decembermining2026.ui.theme.SkyBlue

@Composable
fun ProfileTab(
    profile: UserProfile,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "My Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LightCardBg)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Username: " + profile.username, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Email: " + profile.email, fontSize = 14.sp, color = NavyText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Mining User ID: " + profile.userId, fontSize = 14.sp, color = RoyalBlue, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Referral Code: " + profile.referralCode, fontSize = 14.sp, color = SkyBlue, fontWeight = FontWeight.Bold)
                if (profile.referredBy != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Referred By: " + profile.referredBy, fontSize = 13.sp, color = NavyText)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
        ) {
            Text(text = "Log Out", fontWeight = FontWeight.Bold)
        }
    }
}
