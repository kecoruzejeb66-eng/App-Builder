package com.hash3.gumaka.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.hash3.gumaka.data.model.Comment
import com.hash3.gumaka.data.model.Message as ChatMsg
import com.hash3.gumaka.data.model.Post
import com.hash3.gumaka.data.model.UserProfile
import com.hash3.gumaka.ui.chat.ChatDetailScreen
import com.hash3.gumaka.ui.chat.ChatListScreen
import com.hash3.gumaka.ui.feed.FeedScreen
import com.hash3.gumaka.ui.profile.ProfileScreen
import com.hash3.gumaka.ui.search.SearchScreen
import com.hash3.gumaka.ui.theme.FacebookBlue

sealed class Screen(val route: String, val title: String) {
    object Feed : Screen("feed", "Home")
    object Chat : Screen("chat", "Chats")
    object Search : Screen("search", "Search")
    object Profile : Screen("profile", "Profile")
}

@Composable
fun MainScreen(
    currentUser: UserProfile?,
    posts: List<Post>,
    allUsers: List<UserProfile>,
    messages: List<ChatMsg>,
    isLoadingPosts: Boolean,
    onRefreshPosts: () -> Unit,
    onCreatePost: (String, String?) -> Unit,
    onToggleLike: (Post) -> Unit,
    onFetchComments: (String, (List<Comment>) -> Unit) -> Unit,
    onAddComment: (String, String) -> Unit,
    onSelectChatFriend: (UserProfile) -> Unit,
    onSendMessage: (UserProfile, String) -> Unit,
    onSearchUsers: (String) -> Unit,
    onLogout: () -> Unit
) {
    var currentTab by remember { mutableStateOf<Screen>(Screen.Feed) }
    var activeChatFriend by remember { mutableStateOf<UserProfile?>(null) }

    if (activeChatFriend != null && currentUser != null) {
        ChatDetailScreen(
            currentUserId = currentUser.id,
            friend = activeChatFriend!!,
            messages = messages,
            onSendMessage = { text -> onSendMessage(activeChatFriend!!, text) },
            onBack = { activeChatFriend = null }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val items = listOf(Screen.Feed, Screen.Chat, Screen.Search, Screen.Profile)
                    items.forEach { screen ->
                        val selected = currentTab == screen
                        NavigationBarItem(
                            icon = {
                                val icon = when (screen) {
                                    Screen.Feed -> Icons.Default.Home
                                    Screen.Chat -> Icons.Default.Message
                                    Screen.Search -> Icons.Default.Search
                                    Screen.Profile -> Icons.Default.Person
                                }
                                Icon(icon, contentDescription = screen.title)
                            },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = { currentTab = screen },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = FacebookBlue, indicatorColor = Color(0xFFE7F3FF))
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (currentTab) {
                    Screen.Feed -> FeedScreen(
                        currentUser = currentUser,
                        posts = posts,
                        isLoading = isLoadingPosts,
                        onRefresh = onRefreshPosts,
                        onCreatePost = onCreatePost,
                        onToggleLike = onToggleLike,
                        onFetchComments = onFetchComments,
                        onAddComment = onAddComment
                    )
                    Screen.Chat -> ChatListScreen(
                        users = allUsers.filter { it.id != currentUser?.id },
                        onSelectChat = {
                            onSelectChatFriend(it)
                            activeChatFriend = it
                        }
                    )
                    Screen.Search -> SearchScreen(
                        onSearch = onSearchUsers,
                        searchResults = allUsers,
                        onSelectUser = {
                            onSelectChatFriend(it)
                            activeChatFriend = it
                        }
                    )
                    Screen.Profile -> ProfileScreen(
                        user = currentUser,
                        userPosts = posts.filter { it.userId == currentUser?.id },
                        onLogout = onLogout,
                        onToggleLike = onToggleLike
                    )
                }
            }
        }
    }
}
