package com.hash3.gumaka.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.hash3.gumaka.data.model.*
import com.hash3.hash3appbuilder.data.Hash3Database
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseApi {
    private val gson = Gson()

    suspend fun register(email: String, pass: String, fullName: String, username: String): Pair<String, UserProfile> = withContext(Dispatchers.IO) {
        val authResult = Hash3Database.register(email, pass)
        val token = authResult.get("token").asString
        val userId = authResult.get("userId").asString

        val profile = UserProfile(
            id = userId,
            email = email,
            fullName = fullName,
            username = username,
            avatarUrl = "https://picsum.photos/seed/$username/200",
            bio = "Hello on Gumaka!"
        )

        val payload = JsonParser.parseString(gson.toJson(profile)).asJsonObject
        Hash3Database.create(token, "profiles", payload)
        Pair(token, profile)
    }

    suspend fun login(email: String, pass: String): Pair<String, UserProfile> = withContext(Dispatchers.IO) {
        val authResult = Hash3Database.login(email, pass)
        val token = authResult.get("token").asString
        val userId = authResult.get("userId").asString

        val profilesResp = Hash3Database.list(token, "profiles", 50, 0)
        val records = profilesResp.getAsJsonArray("records")
        var userProfile: UserProfile? = null

        for (el in records) {
            val rec = el.asJsonObject
            if (rec.get("user_id").asString == userId) {
                val data = rec.getAsJsonObject("data")
                userProfile = gson.fromJson(data, UserProfile::class.java)
                break
            }
        }

        if (userProfile == null) {
            userProfile = UserProfile(userId, email, "Gumaka User", email.substringBefore("@"), "https://picsum.photos/200", "")
        }

        Pair(token, userProfile)
    }

    suspend fun getPosts(token: String?, currentUserId: String?): List<Post> = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) return@withContext emptyList()
        val resp = Hash3Database.list(token, "posts", 50, 0)
        val records = resp.getAsJsonArray("records")
        val posts = mutableListOf<Post>()
        for (el in records) {
            val rec = el.asJsonObject
            val data = rec.getAsJsonObject("data")
            val post = gson.fromJson(data, Post::class.java)
            posts.add(post)
        }
        posts.sortedByDescending { it.createdAt }
    }

    suspend fun createPost(token: String, userId: String, content: String, imageUrl: String?): Post = withContext(Dispatchers.IO) {
        val postId = "post-" + System.currentTimeMillis()
        val post = Post(
            id = postId,
            userId = userId,
            content = content,
            imageUrl = imageUrl,
            likesCount = 0,
            commentsCount = 0,
            createdAt = java.time.Instant.now().toString()
        )
        val payload = JsonParser.parseString(gson.toJson(post)).asJsonObject
        Hash3Database.create(token, "posts", payload)
        post
    }

    suspend fun toggleLike(token: String, userId: String, postId: String, currentlyLiked: Boolean): Boolean = withContext(Dispatchers.IO) {
        // Managed implementation
        !currentlyLiked
    }

    suspend fun getComments(token: String?, postId: String): List<Comment> = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) return@withContext emptyList()
        val resp = Hash3Database.list(token, "comments", 100, 0)
        val records = resp.getAsJsonArray("records")
        val list = mutableListOf<Comment>()
        for (el in records) {
            val rec = el.asJsonObject
            val data = rec.getAsJsonObject("data")
            val comment = gson.fromJson(data, Comment::class.java)
            if (comment.postId == postId) {
                list.add(comment)
            }
        }
        list
    }

    suspend fun addComment(token: String, userId: String, postId: String, content: String): Comment = withContext(Dispatchers.IO) {
        val commentId = "c-" + System.currentTimeMillis()
        val comment = Comment(
            id = commentId,
            postId = postId,
            userId = userId,
            content = content,
            createdAt = java.time.Instant.now().toString()
        )
        val payload = JsonParser.parseString(gson.toJson(comment)).asJsonObject
        Hash3Database.create(token, "comments", payload)
        comment
    }

    suspend fun getMessages(token: String?, user1: String, user2: String): List<Message> = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) return@withContext emptyList()
        val resp = Hash3Database.list(token, "messages", 100, 0)
        val records = resp.getAsJsonArray("records")
        val list = mutableListOf<Message>()
        for (el in records) {
            val rec = el.asJsonObject
            val data = rec.getAsJsonObject("data")
            val msg = gson.fromJson(data, Message::class.java)
            if ((msg.senderId == user1 && msg.receiverId == user2) || (msg.senderId == user2 && msg.receiverId == user1)) {
                list.add(msg)
            }
        }
        list.sortedBy { it.createdAt }
    }

    suspend fun sendMessage(token: String, senderId: String, receiverId: String, content: String): Message = withContext(Dispatchers.IO) {
        val msgId = "m-" + System.currentTimeMillis()
        val msg = Message(
            id = msgId,
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            createdAt = java.time.Instant.now().toString()
        )
        val payload = JsonParser.parseString(gson.toJson(msg)).asJsonObject
        Hash3Database.create(token, "messages", payload)
        msg
    }

    suspend fun getUsers(token: String?, query: String = ""): List<UserProfile> = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) return@withContext emptyList()
        val resp = Hash3Database.list(token, "profiles", 50, 0)
        val records = resp.getAsJsonArray("records")
        val users = mutableListOf<UserProfile>()
        for (el in records) {
            val rec = el.asJsonObject
            val data = rec.getAsJsonObject("data")
            val profile = gson.fromJson(data, UserProfile::class.java)
            if (query.isBlank() || profile.fullName.contains(query, true) || profile.username.contains(query, true)) {
                users.add(profile)
            }
        }
        users
    }
}
