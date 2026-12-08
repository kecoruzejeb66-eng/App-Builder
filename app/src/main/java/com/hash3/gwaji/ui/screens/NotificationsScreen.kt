package com.hash3.gwaji.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.gwaji.data.model.NotificationItem
import com.hash3.gwaji.ui.theme.CardSurface
import com.hash3.gwaji.ui.theme.PrimaryViolet

@Composable
fun NotificationsScreen() {
    val mockNotifications = listOf(
        NotificationItem("1", "New Follower", "@afrobeats_king started following you!", "2m ago", "follow"),
        NotificationItem("2", "Reward Received", "You earned +50 points from your referral code!", "1h ago", "reward"),
        NotificationItem("3", "Post Liked", "@dance_queen liked your recent Gwaji video", "3h ago", "like")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Notifications",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(mockNotifications) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = PrimaryViolet
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(item.message, color = Color.LightGray, fontSize = 13.sp)
                        }
                        Text(item.timeAgo, color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
