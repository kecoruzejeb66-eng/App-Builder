package com.hash3.gumaka.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hash3.gumaka.data.model.UserProfile
import com.hash3.gumaka.ui.theme.FacebookBlue

@Composable
fun SearchScreen(
    onSearch: (String) -> Unit,
    searchResults: List<UserProfile>,
    onSelectUser: (UserProfile) -> Unit
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearch(it)
                    },
                    placeholder = { Text("Search friends, creators...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FacebookBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(searchResults) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = user.avatarUrl ?: "https://picsum.photos/200",
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("@${user.username}", color = Color.Gray, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onSelectUser(user) },
                        colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Message", fontSize = 12.sp)
                    }
                }
                HorizontalDivider(color = Color(0xFFF0F2F5))
            }
        }
    }
}
