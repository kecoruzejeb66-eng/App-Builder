package com.hash3.gumaka.ui.feed

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hash3.gumaka.data.model.Comment
import com.hash3.gumaka.data.model.Post
import com.hash3.gumaka.data.model.UserProfile
import com.hash3.gumaka.ui.theme.FacebookBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    currentUser: UserProfile?,
    posts: List<Post>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onCreatePost: (content: String, imageUrl: String?) -> Unit,
    onToggleLike: (post: Post) -> Unit,
    onFetchComments: (postId: String, callback: (List<Comment>) -> Unit) -> Unit,
    onAddComment: (postId: String, content: String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "gumaka",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = FacebookBlue
                    )
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.DarkGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF0F2F5))) {
            if (isLoading && posts.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    // Create Post Widget
                    item {
                        CreatePostBar(
                            currentUser = currentUser,
                            onClick = { showCreateDialog = true }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    items(posts, key = { it.id }) { post ->
                        PostItem(
                            post = post,
                            onLikeClicked = { onToggleLike(post) },
                            onCommentClicked = { selectedPostForComments = post }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePostDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { content, imageUrl ->
                onCreatePost(content, imageUrl)
                showCreateDialog = false
            }
        )
    }

    selectedPostForComments?.let { post ->
        CommentsBottomSheet(
            post = post,
            onDismiss = { selectedPostForComments = null },
            onFetchComments = { cb -> onFetchComments(post.id, cb) },
            onAddComment = { text -> onAddComment(post.id, text) }
        )
    }
}

@Composable
fun CreatePostBar(currentUser: UserProfile?, onClick: () -> Unit) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = currentUser?.avatarUrl ?: "https://picsum.photos/200",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFF0F2F5),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clickable { onClick() }
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = "What's on your mind, ${currentUser?.fullName?.split(" ")?.firstOrNull() ?: "friend"}?",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PostItem(
    post: Post,
    onLikeClicked: () -> Unit,
    onCommentClicked: () -> Unit
) {
    val isLiked = post.isLikedByMe
    val likeBtnColor by animateColorAsState(if (isLiked) FacebookBlue else Color.Gray, label = "likeColor")

    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.profiles?.avatarUrl ?: "https://picsum.photos/200",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.profiles?.fullName ?: "Gumaka User",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF050505)
                    )
                    Text(
                        text = post.createdAt.take(10),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = Color.Gray)
                }
            }

            // Content
            if (post.content.isNotBlank()) {
                Text(
                    text = post.content,
                    fontSize = 14.sp,
                    color = Color(0xFF050505),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Attachment Image
            post.imageUrl?.let { img ->
                if (img.isNotBlank()) {
                    AsyncImage(
                        model = img,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .background(Color.LightGray)
                    )
                }
            }

            // Reaction Bar Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = FacebookBlue, modifier = Modifier.size(18.dp)) {
                        Icon(Icons.Default.ThumbUp, contentDescription = null, tint = Color.White, modifier = Modifier.padding(3.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${post.likesCount}", fontSize = 12.sp, color = Color.Gray)
                }
                Text(text = "${post.commentsCount} comments", fontSize = 12.sp, color = Color.Gray)
            }

            HorizontalDivider(color = Color(0xFFE4E6EB), modifier = Modifier.padding(horizontal = 12.dp))

            // Buttons (Like / Comment)
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onLikeClicked,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp, contentDescription = null, tint = likeBtnColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Like", color = likeBtnColor, fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Normal)
                }
                TextButton(
                    onClick = onCommentClicked,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Comment", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun CreatePostDialog(
    onDismiss: () -> Unit,
    onSubmit: (content: String, imageUrl: String?) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Post", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("What's on your mind?") },
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    placeholder = { Text("Image URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(content, imageUrl.ifBlank { null }) },
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue)
            ) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    onDismiss: () -> Unit,
    onFetchComments: ((List<Comment>) -> Unit) -> Unit,
    onAddComment: (String) -> Unit
) {
    var comments by remember { mutableStateOf<List<Comment>>(emptyList()) }
    var textInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(post.id) {
        onFetchComments { fetched ->
            comments = fetched
            isLoading = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxHeight(0.8f).padding(16.dp)) {
            Text("Comments", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
            HorizontalDivider()

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (comments.isEmpty()) {
                    Text("No comments yet. Be the first to comment!", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)) {
                        items(comments) { comment ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                AsyncImage(
                                    model = comment.profiles?.avatarUrl ?: "https://picsum.photos/200",
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp).clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Color(0xFFF0F2F5),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(comment.profiles?.fullName ?: "User", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(comment.content, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Write a comment...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onAddComment(textInput)
                            textInput = ""
                            onFetchComments { comments = it }
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = FacebookBlue)
                }
            }
        }
    }
}
