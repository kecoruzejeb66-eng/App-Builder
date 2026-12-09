package com.hash3.gumaka.data.model

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val id: String,
    val email: String? = null,
    @SerializedName("full_name") val fullName: String,
    val username: String,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    val bio: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthState(
    val accessToken: String? = null,
    val user: UserProfile? = null,
    val isAuthenticated: Boolean = false
)

data class Post(
    val id: String,
    @SerializedName("user_id") val userId: String,
    val content: String,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("likes_count") val likesCount: Int = 0,
    @SerializedName("comments_count") val commentsCount: Int = 0,
    @SerializedName("created_at") val createdAt: String,
    // Joined user profile info
    val profiles: UserProfile? = null,
    var isLikedByMe: Boolean = false
)

data class CreatePostRequest(
    @SerializedName("user_id") val userId: String,
    val content: String,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class Comment(
    val id: String,
    @SerializedName("post_id") val postId: String,
    @SerializedName("user_id") val userId: String,
    val content: String,
    @SerializedName("created_at") val createdAt: String,
    val profiles: UserProfile? = null
)

data class CreateCommentRequest(
    @SerializedName("post_id") val postId: String,
    @SerializedName("user_id") val userId: String,
    val content: String
)

data class Message(
    val id: String,
    @SerializedName("sender_id") val senderId: String,
    @SerializedName("receiver_id") val receiverId: String,
    val content: String,
    @SerializedName("created_at") val createdAt: String,
    val profiles: UserProfile? = null
)

data class SendMessageRequest(
    @SerializedName("sender_id") val senderId: String,
    @SerializedName("receiver_id") val receiverId: String,
    val content: String
)

data class LikeRecord(
    @SerializedName("post_id") val postId: String,
    @SerializedName("user_id") val userId: String
)
