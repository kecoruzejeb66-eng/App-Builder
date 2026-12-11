package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.hash3.puchreck.AppState
import com.hash3.puchreck.data.Profile

@Composable
fun SearchScreen(state: AppState, onSearch: (String) -> Unit, onProfile: (String) -> Unit, onFollow: (Profile) -> Unit) {
    var query by rememberSaveable { mutableStateOf(state.searchQuery) }
    val keyboard = LocalSoftwareKeyboardController.current
    LazyColumn(modifier = Modifier.fillMaxSize().background(BlueBackground), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeading("Find your people", "A new connection starts with hello.") }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(60); onSearch(it) },
                    label = { Text("Search by name") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = BluePrimary) },
                    singleLine = true,
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide(); onSearch(query) })
                )
                Button(
                    onClick = { keyboard?.hide(); onSearch(query) },
                    enabled = !state.busy,
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    Text(if (query.isBlank()) "Browse community" else "Search people", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (state.people.isEmpty() && !state.busy) item {
            EmptyState(if (state.searched) "No people found" else "Reconnect. Discover. Belong.",
                if (state.searched) "Try a different name or browse the community." else "Search for a friend or browse everyone in Puch Reck.")
        }
        items(state.people, key = { it.id }) { person ->
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth().clickable { onProfile(person.id) },
                shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BlueSurface)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(person.display_name, person.avatar_url)
                    Column(Modifier.weight(1f)) {
                        Text(person.display_name, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${person.followers_count} followers", style = MaterialTheme.typography.bodySmall, color = BlueTextSecondary)
                        if (person.bio.isNotBlank()) Text(person.bio, maxLines = 2, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                    if (person.id != state.userId) {
                        OutlinedButton(onClick = { onFollow(person) }, enabled = !state.busy,
                            contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Text(if (person.is_following) "Following" else "Follow", color = BluePrimary)
                        }
                    }
                }
            }
        }
    }
}
