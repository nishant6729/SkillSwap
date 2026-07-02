package com.example.skillswaps.data.repository

import android.content.Context
import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository that wraps FirestoreHelper for all user-related operations.
 * Provides a clean data layer between ViewModels and Firebase.
 */
class UserRepository(
    private val firestoreHelper: FirestoreHelper = FirestoreHelper()
) {
    private val auth = FirebaseAuth.getInstance()

    val currentUid: String
        get() = auth.currentUser?.uid ?: ""

    // ─── User Data ────────────────────────────────────────

    suspend fun getCurrentUser(): Result<User> = runCatching {
        firestoreHelper.getUserData() ?: throw Exception("User data not found")
    }

    suspend fun getUserById(uid: String): Result<User> = runCatching {
        firestoreHelper.getUserByUid(uid) ?: throw Exception("User not found: $uid")
    }

    suspend fun getUsersByIds(ids: List<String>): Result<List<User>> = runCatching {
        firestoreHelper.getUsersByIds(ids)
    }

    suspend fun updateProfile(updates: Map<String, Any>, context: Context): Result<Unit> = runCatching {
        firestoreHelper.updateUserFields(updates, context)
    }

    suspend fun storeUserData(user: User, context: Context): Result<Unit> = runCatching {
        firestoreHelper.storeUserData(user, context)
    }

    // ─── User List (Home) ─────────────────────────────────

    suspend fun getUsersPage(
        pageSize: Long,
        lastSnapshot: DocumentSnapshot?
    ): Result<Pair<List<User>, DocumentSnapshot?>> = runCatching {
        withContext(Dispatchers.IO) {
            firestoreHelper.getUsersPage(pageSize, lastSnapshot)
        }
    }

    // ─── Like / Dislike / Votes ───────────────────────────

    suspend fun upvoteUser(targetUid: String): Result<Unit> = runCatching {
        firestoreHelper.setUpvote(targetUid, shouldUpvote = true)
    }

    suspend fun downvoteUser(targetUid: String): Result<Unit> = runCatching {
        firestoreHelper.setDownvote(targetUid, shouldDownvote = true)
    }

    suspend fun removeUpvote(targetUid: String): Result<Unit> = runCatching {
        firestoreHelper.setUpvote(targetUid, shouldUpvote = false)
    }

    suspend fun removeDownvote(targetUid: String): Result<Unit> = runCatching {
        firestoreHelper.setDownvote(targetUid, shouldDownvote = false)
    }

    // ─── Swap Operations ──────────────────────────────────

    suspend fun swapSkills(
        currentUid: String,
        targetUid: String,
        availability: List<String>,
        context: Context
    ): Result<Unit> = runCatching {
        firestoreHelper.swapSkills(currentUid, targetUid, availability, context)
    }

    suspend fun acceptSwapRequest(targetUid: String): Result<Unit> = runCatching {
        firestoreHelper.acceptSwapRequest(targetUid)
    }

    suspend fun getRequestReceivedList(): Result<List<String>> = runCatching {
        firestoreHelper.getRequestReceivedList()
    }

    suspend fun getSwapDoneList(): Result<List<String>> = runCatching {
        firestoreHelper.getSwapDoneList()
    }

    // ─── Friends ──────────────────────────────────────────

    suspend fun getFriendRequestsList(): Result<List<String>> = runCatching {
        firestoreHelper.getFriendRequestsList()
    }

    suspend fun acceptFriendRequest(
        senderUid: String,
        context: Context,
        onComplete: () -> Unit
    ): Result<Unit> = runCatching {
        firestoreHelper.acceptFriendRequest(senderUid, context, onComplete)
    }

    fun updateField(
        collection: String,
        docId: String,
        field: String,
        value: Any,
        onComplete: () -> Unit = {},
        onError: (Exception) -> Unit = {}
    ) {
        firestoreHelper.updateField(collection, docId, field, value, onComplete, onError)
    }

    // ─── Liked Users ──────────────────────────────────────

    suspend fun getLikedUserIds(): Result<List<String>> = runCatching {
        firestoreHelper.getCurrentUserLikedIds()
    }

    suspend fun getUsersFromIds(ids: List<String>): Result<List<User>> = runCatching {
        firestoreHelper.getUsersFromIds(ids)
    }
}
