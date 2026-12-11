package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.hash3.puchreck.AppViewModel

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuchReckApp(model: AppViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snack.showSnackbar(it)
            model.clearMessage()
        }
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, state.signedIn) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && state.signedIn) model.refreshHome()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    if (!state.signedIn) {
        Scaffold(
            containerColor = BlueBackground,
            snackbarHost = { SnackbarHost(snack) }
        ) {
            AuthScreen(state.busy, model::authenticate, model::resetPassword, Modifier.padding(it))
        }
        return
    }

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "home"
    val tabs = remember { listOf(
        Tab("home", "Home", Icons.Default.Home),
        Tab("search", "People", Icons.Default.Search),
        Tab("create", "Post", Icons.Default.AddCircleOutline),
        Tab("alerts", "Alerts", Icons.Default.NotificationsNone),
        Tab("me", "You", Icons.Default.PersonOutline)
    ) }
    fun switchTab(destination: String) {
        nav.navigate(destination) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openProfile: (String) -> Unit = { id ->
        if (id == state.userId) switchTab("me") else nav.navigate("profile/$id") { launchSingleTop = true }
    }
    Scaffold(
        containerColor = BlueBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlueBackground),
                title = { Text("puch reck", fontWeight = FontWeight.ExtraBold, color = BluePrimary) },
                navigationIcon = {
                    if (route.startsWith("profile")) IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        model.refreshHome()
                        if (route.startsWith("profile")) entry?.arguments?.getString("id")?.let(model::loadProfile)
                    }, enabled = !state.busy) { Icon(Icons.Default.Refresh, "Refresh", tint = BluePrimary) }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = BlueSurface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = { switchTab(tab.route) },
                        icon = {
                            BadgedBox(badge = {
                                if (tab.route == "alerts" && state.notifications.any { it.read_at == null }) Badge()
                            }) { Icon(tab.icon, tab.label) }
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = BlueTextSecondary,
                            unselectedTextColor = BlueTextSecondary
                        )
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snack) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(BlueBackground)) {
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = BluePrimary)
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.weight(1f)) {
                composable("home") {
                    FeedScreen(state, { switchTab("create") }, openProfile, model::like, model::openComments, model::deletePost)
                }
                composable("search") {
                    SearchScreen(state, model::searchPeople, openProfile, model::follow)
                }
                composable("create") {
                    CreatePostScreen(state.me, state.busy) { body, photo ->
                        model.publish(body, photo) { switchTab("home") }
                    }
                }
                composable("alerts") {
                    NotificationsScreen(state, model::markNotificationsRead, openProfile)
                }
                composable("me") {
                    ProfileScreen(state.me, state.myPosts, state, false, openProfile, model::like,
                        model::openComments, model::deletePost, model::follow, model::saveProfile, model::signOut)
                }
                composable("profile/{id}") { backStack ->
                    val id = backStack.arguments?.getString("id").orEmpty()
                    LaunchedEffect(id) { model.loadProfile(id) }
                    ProfileScreen(state.profile, state.profilePosts, state, state.profileLoading,
                        openProfile, model::like, model::openComments, model::deletePost,
                        model::follow, model::saveProfile, model::signOut)
                }
            }
        }
    }
    if (state.commentPostId != null) {
        CommentsSheet(state, model::closeComments, model::addComment, model::deleteComment) { id ->
            model.closeComments()
            openProfile(id)
        }
    }
}