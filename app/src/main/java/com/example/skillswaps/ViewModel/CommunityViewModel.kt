package com.example.skillswaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillswaps.data.repository.CommunityRepository
import com.example.skillswaps.dataclasses.CommunityPost
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false,
    val selectedCategory: String? = null,
    val selectedTab: Int = 0
)

data class PostDetailUiState(
    val post: CommunityPost? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class CommunityViewModel(
    private val repository: CommunityRepository = CommunityRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    private val _postDetailState = MutableStateFlow(PostDetailUiState())
    val postDetailState: StateFlow<PostDetailUiState> = _postDetailState.asStateFlow()

    private val pageSize = 10
    private var lastSnapshot: DocumentSnapshot? = null

    private val postTypes = listOf("exchange", "request", "discussion")

    val currentPostType: String
        get() = postTypes.getOrElse(_uiState.value.selectedTab) { "exchange" }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
        refreshPosts()
    }

    fun selectCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        refreshPosts()
    }

    fun refreshPosts() {
        lastSnapshot = null
        loadPosts(reset = true)
    }

    fun loadPosts(reset: Boolean = false) {
        val state = _uiState.value
        if (!reset && (state.isLoadingMore || state.endReached)) return

        viewModelScope.launch {
            if (reset) {
                _uiState.value = state.copy(isLoading = true, error = null, posts = emptyList())
                lastSnapshot = null
            } else {
                _uiState.value = state.copy(isLoadingMore = true)
            }

            val result = if (state.selectedCategory == null) {
                repository.getPostsByType(currentPostType, pageSize, lastSnapshot)
            } else {
                repository.getPostsByTypeAndCategory(
                    currentPostType, state.selectedCategory, pageSize, lastSnapshot
                )
            }

            result
                .onSuccess { (posts, lastDoc) ->
                    lastSnapshot = lastDoc
                    val currentPosts = if (reset) posts else _uiState.value.posts + posts
                    _uiState.value = _uiState.value.copy(
                        posts = currentPosts,
                        isLoading = false,
                        isLoadingMore = false,
                        endReached = posts.size < pageSize || lastDoc == null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        error = e.message ?: "Failed to load posts"
                    )
                }
        }
    }

    fun loadPostDetail(postId: String) {
        viewModelScope.launch {
            _postDetailState.value = PostDetailUiState(isLoading = true)
            repository.getPostById(postId)
                .onSuccess { post ->
                    _postDetailState.value = PostDetailUiState(post = post)
                }
                .onFailure { e ->
                    _postDetailState.value = PostDetailUiState(error = e.message)
                }
        }
    }

    suspend fun createPost(post: CommunityPost): Result<String> {
        return repository.createPost(post)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
