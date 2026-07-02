package com.example.skillswaps.data.repository

import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.CommunityPost
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository wrapping FirestoreHelper for community post operations.
 */
class CommunityRepository(
    private val firestoreHelper: FirestoreHelper = FirestoreHelper()
) {
    suspend fun getPostsByType(
        type: String,
        pageSize: Int,
        lastDocument: DocumentSnapshot?
    ): Result<Pair<List<CommunityPost>, DocumentSnapshot?>> = runCatching {
        withContext(Dispatchers.IO) {
            firestoreHelper.getCommunityPostsByTypePage(type, pageSize, lastDocument)
        }
    }

    suspend fun getPostsByTypeAndCategory(
        type: String,
        category: String,
        pageSize: Int,
        lastDocument: DocumentSnapshot?
    ): Result<Pair<List<CommunityPost>, DocumentSnapshot?>> = runCatching {
        withContext(Dispatchers.IO) {
            firestoreHelper.getCommunityPostsByTypeAndCategoryPage(type, category, pageSize, lastDocument)
        }
    }

    suspend fun getPostById(postId: String): Result<CommunityPost> = runCatching {
        firestoreHelper.getCommunityPostById(postId)
            ?: throw Exception("Post not found: $postId")
    }

    suspend fun createPost(post: CommunityPost): Result<String> = runCatching {
        firestoreHelper.createCommunityPost(post)
            ?: throw Exception("Failed to create post")
    }
}
