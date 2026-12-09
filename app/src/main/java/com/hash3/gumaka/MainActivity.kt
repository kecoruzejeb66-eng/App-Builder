package com.hash3.gumaka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.hash3.gumaka.data.local.UserPreferences
import com.hash3.gumaka.data.model.Comment
import com.hash3.gumaka.data.model.Message
import com.hash3.gumaka.data.model.Post
import com.hash3.gumaka.data.model.UserProfile
import com.hash3.gumaka.data.remote.SupabaseApi
import com.hash3.gumaka.ui.auth.AuthScreen
import com.hash3.gumaka.ui.navigation.MainScreen
import com.hash3.gumaka.ui.theme.GumakaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val api = SupabaseApi()
    private lateinit var userPrefs: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userPrefs = UserPreferences(applicationContext)

        setContent {
            GumakaTheme {
                Surface {
                    val scope = rememberCoroutineScope()
                    val savedToken by userPrefs.authToken.collectAsState(initial = null)
                    val savedUser by userPrefs.userProfile.collectAsState(initial = null)

                    var currentToken by remember { mutableStateOf<String?>(null) }
                    var currentUser by remember { mutableStateOf<UserProfile?>(null) }
                    var isLoadingAuth by remember { mutableStateOf(false) }
                    var authError by remember { mutableStateOf<String?>(null) }

                    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
                    var isLoadingPosts by remember { mutableStateOf(false) }
                    var allUsers by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
                    var messages by remember { mutableStateOf<List<Message>>(emptyList()) }

                    // Sync DataStore flow to state
                    LaunchedEffect(savedToken, savedUser) {
                        if (savedToken != null && savedUser != null) {
                            currentToken = savedToken
                            currentUser = savedUser
                        }
                    }

                    // Load posts & users when logged in
                    val loadInitialData = {
                        scope.launch {
                            isLoadingPosts = true
                            posts = api.getPosts(currentToken, currentUser?.id)
                            allUsers = api.getUsers(currentToken)
                            isLoadingPosts = false
                        }
                    }

                    LaunchedEffect(currentToken) {
                        if (!currentToken.isNullOrBlank()) {
                            loadInitialData()
                        }
                    }

                    if (currentToken == null || currentUser == null) {
                        AuthScreen(
                            onAuthSuccess = { token, user ->
                                currentToken = token
                                currentUser = user
                                scope.launch { userPrefs.saveSession(token, user) }
                            },
                            onLoginSubmit = { email, pass ->
                                scope.launch {
                                    isLoadingAuth = true
                                    authError = null
                                    try {
                                        val (tok, usr) = api.login(email, pass)
                                        currentToken = tok
                                        currentUser = usr
                                        userPrefs.saveSession(tok, usr)
                                    } catch (e: Exception) {
                                        authError = e.localizedMessage ?: "Authentication failed"
                                    } finally {
                                        isLoadingAuth = false
                                    }
                                }
                            },
                            onRegisterSubmit = { email, pass, name, uname ->
                                scope.launch {
                                    isLoadingAuth = true
                                    authError = null
                                    try {
                                        val (tok, usr) = api.register(email, pass, name, uname)
                                        currentToken = tok
                                        currentUser = usr
                                        userPrefs.saveSession(tok, usr)
                                    } catch (e: Exception) {
                                        authError = e.localizedMessage ?: "Registration failed"
                                    } finally {
                                        isLoadingAuth = false
                                    }
                                }
                            },
                            isLoading = isLoadingAuth,
                            errorMessage = authError
                        )
                    } else {
                        MainScreen(
                            currentUser = currentUser,
                            posts = posts,
                            allUsers = allUsers,
                            messages = messages,
                            isLoadingPosts = isLoadingPosts,
                            onRefreshPosts = { loadInitialData() },
                            onCreatePost = { text, img ->
                                scope.launch {
                                    val token = currentToken ?: return@launch
                                    val usr = currentUser ?: return@launch
                                    api.createPost(token, usr.id, text, img)
                                    posts = api.getPosts(token, usr.id)
                                }
                            },
                            onToggleLike = { post ->
                                scope.launch {
                                    val token = currentToken ?: return@launch
                                    val usr = currentUser ?: return@launch
                                    val newIsLiked = api.toggleLike(token, usr.id, post.id, post.isLikedByMe)
                                    posts = posts.map {
                                        if (it.id == post.id) {
                                            val count = if (newIsLiked) it.likesCount + 1 else (it.likesCount - 1).coerceAtLeast(0)
                                            it.copy(likesCount = count, isLikedByMe = newIsLiked)
                                        } else it
                                    }
                                }
                            },
                            onFetchComments = { postId, callback ->
                                scope.launch {
                                    val commentsList = api.getComments(currentToken, postId)
                                    callback(commentsList)
                                }
                            },
                            onAddComment = { postId, text ->
                                scope.launch {
                                    val token = currentToken ?: return@launch
                                    val usr = currentUser ?: return@launch
                                    api.addComment(token, usr.id, postId, text)
                                    posts = api.getPosts(token, usr.id)
                                }
                            },
                            onSelectChatFriend = { friend ->
                                scope.launch {
                                    val token = currentToken ?: return@launch
                                    val usr = currentUser ?: return@launch
                                    messages = api.getMessages(token, usr.id, friend.id)
                                }
                            },
                            onSendMessage = { friend, text ->
                                scope.launch {
                                    val token = currentToken ?: return@launch
                                    val usr = currentUser ?: return@launch
                                    api.sendMessage(token, usr.id, friend.id, text)
                                    messages = api.getMessages(token, usr.id, friend.id)
                                }
                            },
                            onSearchUsers = { q ->
                                scope.launch {
                                    allUsers = api.getUsers(currentToken, q)
                                }
                            },
                            onLogout = {
                                scope.launch {
                                    userPrefs.clearSession()
                                    currentToken = null
                                    currentUser = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
