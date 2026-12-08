package com.hash3.gwaji.data.model

data class UserProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String = "",
    val referralCode: String = "",
    val points: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val likesCount: Int = 0
)

data class VideoPost(
    val id: String,
    val authorId: String,
    val authorUsername: String,
    val authorAvatar: String,
    val videoUrl: String,
    val caption: String,
    val audioTitle: String = "Original Audio",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,
    val isFollowing: Boolean = false,
    val createdAt: String = ""
)

data class Comment(
    val id: String,
    val videoId: String,
    val authorName: String,
    val authorAvatar: String,
    val text: String,
    val createdAt: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val type: String // "like", "comment", "follow", "reward"
)
