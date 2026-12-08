package com.hash3.gwaji.data.repository

import com.hash3.gwaji.data.model.Comment
import com.hash3.gwaji.data.model.NotificationItem
import com.hash3.gwaji.data.model.UserProfile
import com.hash3.gwaji.data.model.VideoPost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GwajiRepository {

    private val _feedPosts = MutableStateFlow<List<VideoPost>>(emptyList())
    val feedPosts: StateFlow<List<VideoPost>> = _feedPosts.asStateFlow()

    private val _currentUser = MutableStateFlow<UserProfile?>(
        UserProfile(
            id = "usr_101",
            username = "@gwaji_creator",
            displayName = "Gwaji Star",
            avatarUrl = "https://picsum.photos/200/200?random=1",
            bio = "Creating content & exploring the Gwaji vibe ✨",
            referralCode = "GWAJI-9821",
            points = 250,
            followersCount = 1240,
            followingCount = 180,
            likesCount = 8900
        )
    )
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _feedPosts.value = listOf(
            VideoPost(
                id = "v1",
                authorId = "u1",
                authorUsername = "@afrobeats_king",
                authorAvatar = "https://picsum.photos/150/150?random=10",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                caption = "New sound drop on Gwaji! Turn up the volume 🎶🔥 #GwajiVibes #Afrobeats",
                audioTitle = "Original Sound - Afrobeats King",
                likesCount = 1420,
                commentsCount = 89,
                sharesCount = 340,
                isLiked = false,
                isFollowing = false
            ),
            VideoPost(
                id = "v2",
                authorId = "u2",
                authorUsername = "@dance_queen",
                authorAvatar = "https://picsum.photos/150/150?random=11",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                caption = "Challenging everyone to try this new step 💃💃 #GwajiChallenge",
                audioTitle = "Gwaji Beat Vol 3",
                likesCount = 3890,
                commentsCount = 210,
                sharesCount = 650,
                isLiked = true,
                isFollowing = true
            ),
            VideoPost(
                id = "v3",
                authorId = "u3",
                authorUsername = "@street_foodie",
                authorAvatar = "https://picsum.photos/150/150?random=12",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                caption = "Best street food spot you need to visit this weekend! 🍔🌶️",
                audioTitle = "Foodie Vibes - Original Audio",
                likesCount = 890,
                commentsCount = 45,
                sharesCount = 120,
                isLiked = false,
                isFollowing = false
            )
        )
    }

    fun toggleLike(postId: String) {
        _feedPosts.value = _feedPosts.value.map { post ->
            if (post.id == postId) {
                val newLiked = !post.isLiked
                val newCount = if (newLiked) post.likesCount + 1 else post.likesCount - 1
                post.copy(isLiked = newLiked, likesCount = newCount)
            } else post
        }
    }

    fun toggleFollow(authorId: String) {
        _feedPosts.value = _feedPosts.value.map { post ->
            if (post.authorId == authorId) {
                post.copy(isFollowing = !post.isFollowing)
            } else post
        }
    }

    fun addPost(caption: String, videoUrl: String) {
        val user = _currentUser.value
        val newPost = VideoPost(
            id = "v_" + System.currentTimeMillis(),
            authorId = user?.id ?: "guest",
            authorUsername = user?.username ?: "@me",
            authorAvatar = user?.avatarUrl ?: "https://picsum.photos/200/200",
            videoUrl = videoUrl.ifEmpty { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" },
            caption = caption,
            audioTitle = "Original Sound - " + (user?.displayName ?: "Creator"),
            likesCount = 0,
            commentsCount = 0,
            sharesCount = 0,
            isLiked = false,
            isFollowing = true
        )
        _feedPosts.value = listOf(newPost) + _feedPosts.value
    }
}
