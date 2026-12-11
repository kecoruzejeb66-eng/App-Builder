package com.hash3.puchreck.data

class AuthExpired(override val message: String = "Session expired. Please sign in again.") : Exception(message)

data class Profile(
    val id: String,
    val display_name: String,
    val bio: String = "",
    val avatar_url: String? = null,
    val followers_count: Int = 0,
    val following_count: Int = 0,
    val posts_count: Int = 0,
    val is_following: Boolean = false
)

data class Post(
    val id: String,
    val user_id: String,
    val body: String,
    val image_url: String? = null,
    val created_at: String,
    val author_name: String,
    val author_avatar: String? = null,
    val likes_count: Int = 0,
    val comments_count: Int = 0,
    val liked: Boolean = false
)

data class Comment(
    val id: String,
    val post_id: String,
    val user_id: String,
    val body: String,
    val created_at: String,
    val author_name: String,
    val author_avatar: String? = null
)

data class SocialNotification(
    val id: String,
    val actor_id: String,
    val actor_name: String,
    val actor_avatar: String? = null,
    val kind: String,
    val post_id: String? = null,
    val created_at: String,
    val read_at: String? = null
)
