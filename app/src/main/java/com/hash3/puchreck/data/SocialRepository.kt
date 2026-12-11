package com.hash3.puchreck.data

import android.content.Context
import android.net.Uri
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant

private fun JsonObject.str(key: String): String = get(key)?.takeIf { !it.isJsonNull }?.asString.orEmpty()
private fun JsonObject.strOrNull(key: String): String? = get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
private fun JsonObject.getObject(key: String): JsonObject? = get(key)?.takeIf { it.isJsonObject }?.asJsonObject
private fun JsonObject.recordsList(): List<JsonObject> {
    val arr = getAsJsonArray("records") ?: return emptyList()
    val list = mutableListOf<JsonObject>()
    for (elem in arr) {
        if (elem.isJsonObject) list.add(elem.asJsonObject)
    }
    return list
}

class SocialRepository(context: Context) {
    private val session = SessionStore(context)
    val userId: String get() = session.userId
    val hasSession: Boolean get() = session.hasSession

    suspend fun authenticate(email: String, password: String, name: String, signUp: Boolean): Boolean = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        require(android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) { "Enter a valid email address." }
        require(password.length >= 8) { "Use a password with at least 8 characters." }
        
        if (signUp) {
            require(name.trim().length in 1..60) { "Your name must have 1–60 characters." }
            Hash3Database.register(cleanEmail, password)
            false
        } else {
            val loginRes = Hash3Database.login(cleanEmail, password)
            val token = loginRes.strOrNull("token") ?: throw IllegalStateException(loginRes.strOrNull("error") ?: "Invalid credentials.")
            val uid = loginRes.strOrNull("userId") ?: throw IllegalStateException("User ID missing.")
            session.save(token, uid)
            
            try {
                Hash3Database.get(token, "profiles", uid)
            } catch (_: Exception) {
                val profileObj = JsonObject().apply {
                    addProperty("display_name", if (name.isNotBlank()) name.trim() else cleanEmail.substringBefore("@"))
                    addProperty("bio", "")
                    addProperty("avatar_url", "")
                }
                runCatching { Hash3Database.create(token, "profiles", profileObj) }
            }
            true
        }
    }

    suspend fun resetPassword(email: String): Unit = withContext(Dispatchers.IO) {
        require(android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) { "Enter your email first." }
        Hash3Database.resetPassword(email.trim().lowercase())
        Unit
    }

    suspend fun signOut(): Unit = withContext(Dispatchers.IO) {
        runCatching { Hash3Database.logout(session.token) }
        session.clear()
        Unit
    }

    fun clearSession() = session.clear()

    suspend fun profile(id: String): Profile = withContext(Dispatchers.IO) {
        val token = session.token
        val records = runCatching { Hash3Database.list(token, "profiles", 100, 0).recordsList() }.getOrDefault(emptyList())
        val rec = records.firstOrNull { it.str("user_id") == id || it.str("id") == id }
        
        val data = rec?.getObject("data")
        val displayName = data?.str("display_name")?.ifBlank { null } ?: "Community Member"
        val bio = data?.str("bio").orEmpty()
        val avatarUrl = data?.strOrNull("avatar_url")

        val follows = runCatching { Hash3Database.list(token, "follows", 500, 0).recordsList() }.getOrDefault(emptyList())
        val followersCount = follows.count { it.getObject("data")?.str("following_id") == id }
        val followingCount = follows.count { it.getObject("data")?.str("follower_id") == id }
        val isFollowing = follows.any { 
            val d = it.getObject("data")
            d?.str("follower_id") == userId && d?.str("following_id") == id
        }

        val posts = runCatching { Hash3Database.list(token, "posts", 200, 0).recordsList() }.getOrDefault(emptyList())
        val postsCount = posts.count { it.getObject("data")?.str("user_id") == id }

        Profile(
            id = id,
            display_name = displayName,
            bio = bio,
            avatar_url = avatarUrl,
            followers_count = followersCount,
            following_count = followingCount,
            posts_count = postsCount,
            is_following = isFollowing
        )
    }

    suspend fun posts(author: String? = null): List<Post> = withContext(Dispatchers.IO) {
        val token = session.token
        val postsRecords = runCatching { Hash3Database.list(token, "posts", 50, 0).recordsList() }.getOrDefault(emptyList())
        val likesRecords = runCatching { Hash3Database.list(token, "likes", 500, 0).recordsList() }.getOrDefault(emptyList())
        val commentsRecords = runCatching { Hash3Database.list(token, "comments", 500, 0).recordsList() }.getOrDefault(emptyList())
        
        val profilesMap = mutableMapOf<String, Profile>()
        runCatching {
            val profRecords = Hash3Database.list(token, "profiles", 100, 0).recordsList()
            for (p in profRecords) {
                val uid = p.str("user_id").ifBlank { p.str("id") }
                val data = p.getObject("data")
                if (uid.isNotBlank() && data != null) {
                    profilesMap[uid] = Profile(
                        id = uid,
                        display_name = data.str("display_name").ifBlank { "Member" },
                        bio = data.str("bio"),
                        avatar_url = data.strOrNull("avatar_url")
                    )
                }
            }
        }

        val list = mutableListOf<Post>()
        for (obj in postsRecords) {
            val id = obj.str("id")
            if (id.isBlank()) continue
            val data = obj.getObject("data") ?: continue
            val uid = data.str("user_id")
            if (uid.isBlank()) continue
            if (author != null && uid != author) continue

            val body = data.str("body")
            val imageUrl = data.strOrNull("image_url")
            val createdAt = obj.str("created_at").ifBlank { Instant.now().toString() }
            
            val authorProf = profilesMap[uid]
            val likesCount = likesRecords.count { it.getObject("data")?.str("post_id") == id }
            val commentsCount = commentsRecords.count { it.getObject("data")?.str("post_id") == id }
            val liked = likesRecords.any {
                val d = it.getObject("data")
                d?.str("post_id") == id && d?.str("user_id") == userId
            }

            list.add(Post(
                id = id,
                user_id = uid,
                body = body,
                image_url = imageUrl,
                created_at = createdAt,
                author_name = authorProf?.display_name ?: "Community Member",
                author_avatar = authorProf?.avatar_url,
                likes_count = likesCount,
                comments_count = commentsCount,
                liked = liked
            ))
        }
        list.sortedByDescending { it.created_at }
    }

    suspend fun searchPeople(query: String): List<Profile> = withContext(Dispatchers.IO) {
        val token = session.token
        val clean = query.trim().lowercase()
        val profs = runCatching { Hash3Database.list(token, "profiles", 100, 0).recordsList() }.getOrDefault(emptyList())
        
        val result = mutableListOf<Profile>()
        for (p in profs) {
            val uid = p.str("user_id").ifBlank { p.str("id") }
            if (uid.isBlank()) continue
            val data = p.getObject("data") ?: continue
            val name = data.str("display_name")
            if (clean.isNotBlank() && !name.lowercase().contains(clean)) continue
            
            val profileObj = profile(uid)
            result.add(profileObj)
        }
        result
    }

    suspend fun publish(body: String, image: Uri?): Unit = withContext(Dispatchers.IO) {
        val text = body.trim()
        require(text.isNotBlank() || image != null) { "Write something or choose a photo URL." }
        val token = session.token
        val payload = JsonObject().apply {
            addProperty("user_id", userId)
            addProperty("body", text)
            addProperty("image_url", image?.toString().orEmpty())
        }
        Hash3Database.create(token, "posts", payload)
        Unit
    }

    suspend fun deletePost(post: Post): Unit = withContext(Dispatchers.IO) {
        require(post.user_id == userId) { "You can only delete your own posts." }
        val token = session.token
        Hash3Database.delete(token, "posts", post.id)
        
        runCatching {
            val likes = Hash3Database.list(token, "likes", 200, 0).recordsList()
            for (l in likes) {
                if (l.getObject("data")?.str("post_id") == post.id) {
                    val lid = l.str("id")
                    if (lid.isNotBlank()) Hash3Database.delete(token, "likes", lid)
                }
            }
        }
        Unit
    }

    suspend fun like(post: Post): Unit = withContext(Dispatchers.IO) {
        val token = session.token
        val likes = runCatching { Hash3Database.list(token, "likes", 200, 0).recordsList() }.getOrDefault(emptyList())
        
        val existing = likes.firstOrNull {
            val d = it.getObject("data")
            d?.str("post_id") == post.id && d?.str("user_id") == userId
        }

        if (existing != null) {
            val lid = existing.str("id")
            if (lid.isNotBlank()) {
                Hash3Database.delete(token, "likes", lid)
            }
        } else {
            val payload = JsonObject().apply {
                addProperty("post_id", post.id)
                addProperty("user_id", userId)
            }
            Hash3Database.create(token, "likes", payload)
            
            if (post.user_id != userId) {
                val me = profile(userId)
                val notif = JsonObject().apply {
                    addProperty("recipient_id", post.user_id)
                    addProperty("actor_id", userId)
                    addProperty("actor_name", me.display_name)
                    addProperty("actor_avatar", me.avatar_url.orEmpty())
                    addProperty("kind", "like")
                    addProperty("post_id", post.id)
                    addProperty("read_at", "")
                }
                runCatching { Hash3Database.create(token, "notifications", notif) }
            }
        }
        Unit
    }

    suspend fun comments(postId: String): List<Comment> = withContext(Dispatchers.IO) {
        val token = session.token
        val listRes = runCatching { Hash3Database.list(token, "comments", 100, 0).recordsList() }.getOrDefault(emptyList())
        
        val list = mutableListOf<Comment>()
        for (obj in listRes) {
            val id = obj.str("id")
            if (id.isBlank()) continue
            val data = obj.getObject("data") ?: continue
            if (data.str("post_id") != postId) continue
            
            val uid = data.str("user_id")
            if (uid.isBlank()) continue
            val body = data.str("body")
            val createdAt = obj.str("created_at").ifBlank { Instant.now().toString() }
            val authorProf = runCatching { profile(uid) }.getOrNull()

            list.add(Comment(
                id = id,
                post_id = postId,
                user_id = uid,
                body = body,
                created_at = createdAt,
                author_name = authorProf?.display_name ?: "Member",
                author_avatar = authorProf?.avatar_url
            ))
        }
        list.sortedBy { it.created_at }
    }

    suspend fun addComment(postId: String, body: String): Unit = withContext(Dispatchers.IO) {
        require(body.trim().isNotBlank()) { "Comment cannot be empty." }
        val token = session.token
        val payload = JsonObject().apply {
            addProperty("post_id", postId)
            addProperty("user_id", userId)
            addProperty("body", body.trim())
        }
        Hash3Database.create(token, "comments", payload)
        Unit
    }

    suspend fun deleteComment(comment: Comment): Unit = withContext(Dispatchers.IO) {
        require(comment.user_id == userId) { "You can only delete your own comments." }
        val token = session.token
        Hash3Database.delete(token, "comments", comment.id)
        Unit
    }

    suspend fun follow(targetProfile: Profile): Unit = withContext(Dispatchers.IO) {
        val token = session.token
        require(targetProfile.id != userId) { "You cannot follow yourself." }
        
        val follows = runCatching { Hash3Database.list(token, "follows", 500, 0).recordsList() }.getOrDefault(emptyList())
        val existing = follows.firstOrNull {
            val d = it.getObject("data")
            d?.str("follower_id") == userId && d?.str("following_id") == targetProfile.id
        }

        if (existing != null) {
            val fid = existing.str("id")
            if (fid.isNotBlank()) {
                Hash3Database.delete(token, "follows", fid)
            }
        } else {
            val payload = JsonObject().apply {
                addProperty("follower_id", userId)
                addProperty("following_id", targetProfile.id)
            }
            Hash3Database.create(token, "follows", payload)
        }
        Unit
    }

    suspend fun updateProfile(name: String, bio: String, photo: Uri?): Unit = withContext(Dispatchers.IO) {
        val token = session.token
        val profs = runCatching { Hash3Database.list(token, "profiles", 100, 0).recordsList() }.getOrDefault(emptyList())
        val existing = profs.firstOrNull {
            it.str("user_id") == userId || it.str("id") == userId
        }

        val payload = JsonObject().apply {
            addProperty("display_name", name.trim())
            addProperty("bio", bio.trim())
            addProperty("avatar_url", photo?.toString() ?: existing?.getObject("data")?.str("avatar_url").orEmpty())
        }

        if (existing != null) {
            val recId = existing.str("id")
            if (recId.isNotBlank()) {
                Hash3Database.update(token, "profiles", recId, payload)
            } else {
                Hash3Database.create(token, "profiles", payload)
            }
        } else {
            Hash3Database.create(token, "profiles", payload)
        }
        Unit
    }

    suspend fun notifications(): List<SocialNotification> = withContext(Dispatchers.IO) {
        val token = session.token
        val res = runCatching { Hash3Database.list(token, "notifications", 50, 0).recordsList() }.getOrDefault(emptyList())
        
        val list = mutableListOf<SocialNotification>()
        for (obj in res) {
            val id = obj.str("id")
            if (id.isBlank()) continue
            val data = obj.getObject("data") ?: continue
            val recipient = data.str("recipient_id")
            if (recipient != userId) continue

            val actorId = data.str("actor_id")
            val actorName = data.str("actor_name").ifBlank { "Member" }
            val actorAvatar = data.strOrNull("actor_avatar")
            val kind = data.str("kind").ifBlank { "like" }
            val postId = data.strOrNull("post_id")
            val readAt = data.strOrNull("read_at")
            val createdAt = obj.str("created_at").ifBlank { Instant.now().toString() }

            list.add(SocialNotification(
                id = id,
                actor_id = actorId,
                actor_name = actorName,
                actor_avatar = actorAvatar,
                kind = kind,
                post_id = postId,
                created_at = createdAt,
                read_at = readAt
            ))
        }
        list.sortedByDescending { it.created_at }
    }

    suspend fun markNotificationsRead(): Unit = withContext(Dispatchers.IO) {
        val token = session.token
        val res = runCatching { Hash3Database.list(token, "notifications", 50, 0).recordsList() }.getOrDefault(emptyList())
        val now = Instant.now().toString()
        for (obj in res) {
            val data = obj.getObject("data") ?: continue
            if (data.str("recipient_id") == userId && data.strOrNull("read_at") == null) {
                val id = obj.str("id")
                if (id.isBlank()) continue
                data.addProperty("read_at", now)
                runCatching { Hash3Database.update(token, "notifications", id, data) }
            }
        }
        Unit
    }
}