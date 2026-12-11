package com.hash3.puchreck

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.puchreck.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppState(
    val initializing: Boolean = true,
    val signedIn: Boolean = false,
    val userId: String = "",
    val busy: Boolean = false,
    val message: String? = null,
    val me: Profile? = null,
    val posts: List<Post> = emptyList(),
    val myPosts: List<Post> = emptyList(),
    val profile: Profile? = null,
    val profilePosts: List<Post> = emptyList(),
    val profileLoading: Boolean = false,
    val people: List<Profile> = emptyList(),
    val searchQuery: String = "",
    val searched: Boolean = false,
    val notifications: List<SocialNotification> = emptyList(),
    val commentPostId: String? = null,
    val comments: List<Comment> = emptyList(),
    val commentsLoading: Boolean = false
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SocialRepository(application)
    private val mutable = MutableStateFlow(AppState())
    val state = mutable.asStateFlow()
    private var profileJob: Job? = null
    private var commentJob: Job? = null

    init {
        mutable.value = AppState(initializing = false, signedIn = repo.hasSession, userId = repo.userId)
        if (mutable.value.signedIn) refreshHome()
        viewModelScope.launch {
            while (true) {
                delay(45000)
                if (mutable.value.signedIn && !mutable.value.busy) {
                    try {
                        val items = repo.notifications()
                        if (mutable.value.signedIn) mutable.update { it.copy(notifications = items) }
                    } catch (error: CancellationException) { throw error }
                    catch (_: Exception) { }
                }
            }
        }
    }

    fun clearMessage() { mutable.update { it.copy(message = null) } }

    private fun action(block: suspend () -> Unit) {
        if (mutable.value.busy) return
        viewModelScope.launch {
            mutable.update { it.copy(busy = true) }
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (error: AuthExpired) {
                repo.clearSession()
                mutable.value = AppState(initializing = false, message = error.message)
            }
            catch (error: Exception) {
                mutable.update { it.copy(message = error.message ?: "Unable to connect. Please try again.") }
            }
            finally { mutable.update { it.copy(busy = false) } }
        }
    }

    fun authenticate(email: String, password: String, name: String, signUp: Boolean) = action {
        if (repo.authenticate(email, password, name, signUp)) {
            mutable.update { it.copy(signedIn = true, userId = repo.userId) }
            loadHome()
        } else {
            mutable.update { it.copy(message = "Account registered! Please check your email to confirm your account, then return here and sign in.") }
        }
    }

    fun resetPassword(email: String) = action {
        repo.resetPassword(email)
        mutable.update { it.copy(message = "Password reset email sent. Check your inbox to continue.") }
    }

    fun signOut() = action {
        profileJob?.cancel()
        commentJob?.cancel()
        try { repo.signOut() }
        finally { mutable.value = AppState(initializing = false) }
    }

    fun refreshHome() = action { loadHome() }

    private suspend fun loadHome() {
        val me = repo.profile(repo.userId)
        val feed = repo.posts()
        val own = repo.posts(repo.userId)
        val notifications = repo.notifications()
        mutable.update { it.copy(me = me, posts = feed, myPosts = own, notifications = notifications) }
    }

    private suspend fun reloadPosts() {
        val feed = repo.posts()
        val own = repo.posts(repo.userId)
        val profileId = mutable.value.profile?.id
        val other = profileId?.let { repo.posts(it) } ?: emptyList()
        val me = repo.profile(repo.userId)
        mutable.update { it.copy(posts = feed, myPosts = own, profilePosts = other, me = me) }
    }

    fun publish(body: String, image: Uri?, onPublished: () -> Unit) = action {
        repo.publish(body, image)
        mutable.update { it.copy(message = "Your post is live!") }
        onPublished()
        loadHome()
    }

    fun like(post: Post) = action { repo.like(post); reloadPosts() }
    fun deletePost(post: Post) = action {
        repo.deletePost(post)
        reloadPosts()
        mutable.update { it.copy(message = "Post deleted.") }
    }

    fun searchPeople(query: String) = action {
        val people = repo.searchPeople(query)
        mutable.update { it.copy(people = people, searchQuery = query, searched = true) }
    }

    fun loadProfile(id: String) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            mutable.update { it.copy(profile = null, profilePosts = emptyList(), profileLoading = true) }
            try {
                val profile = repo.profile(id)
                val posts = repo.posts(id)
                mutable.update { it.copy(profile = profile, profilePosts = posts) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutable.update { it.copy(message = error.message ?: "Could not load profile.") } }
            finally { mutable.update { it.copy(profileLoading = false) } }
        }
    }

    fun follow(profile: Profile) = action {
        repo.follow(profile)
        val updated = repo.profile(profile.id)
        val me = repo.profile(repo.userId)
        mutable.update { current -> current.copy(
            me = me,
            profile = if (current.profile?.id == updated.id) updated else current.profile,
            people = current.people.map { if (it.id == updated.id) updated else it }
        ) }
    }

    fun saveProfile(name: String, bio: String, photo: Uri?, onSaved: () -> Unit) = action {
        repo.updateProfile(name, bio, photo)
        onSaved()
        loadHome()
        mutable.update { it.copy(message = "Profile updated.") }
    }

    fun openComments(postId: String) {
        commentJob?.cancel()
        commentJob = viewModelScope.launch {
            mutable.update { it.copy(commentPostId = postId, comments = emptyList(), commentsLoading = true) }
            try {
                val comments = repo.comments(postId)
                if (mutable.value.commentPostId == postId) mutable.update { it.copy(comments = comments) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutable.update { it.copy(message = error.message ?: "Could not load comments.") } }
            finally { mutable.update { it.copy(commentsLoading = false) } }
        }
    }

    fun closeComments() {
        commentJob?.cancel()
        mutable.update { it.copy(commentPostId = null, comments = emptyList(), commentsLoading = false) }
    }

    fun addComment(body: String, onSent: () -> Unit) {
        val id = mutable.value.commentPostId ?: return
        action {
            repo.addComment(id, body)
            onSent()
            val comments = repo.comments(id)
            if (mutable.value.commentPostId == id) mutable.update { it.copy(comments = comments) }
            reloadPosts()
        }
    }

    fun deleteComment(comment: Comment) = action {
        repo.deleteComment(comment)
        val comments = repo.comments(comment.post_id)
        if (mutable.value.commentPostId == comment.post_id) mutable.update { it.copy(comments = comments) }
        reloadPosts()
    }

    fun markNotificationsRead() = action {
        repo.markNotificationsRead()
        val items = repo.notifications()
        mutable.update { it.copy(notifications = items) }
    }
}