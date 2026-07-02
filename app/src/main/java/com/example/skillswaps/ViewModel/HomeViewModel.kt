package com.example.skillswaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillswaps.data.repository.UserRepository
import com.example.skillswaps.dataclasses.User
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false,
    val searchQuery: String = ""
)

class HomeViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val pageSize = 5L
    private var lastSnapshot: DocumentSnapshot? = null

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            lastSnapshot = null
            userRepository.getUsersPage(pageSize, null)
                .onSuccess { (users, lastDoc) ->
                    lastSnapshot = lastDoc
                    _uiState.value = _uiState.value.copy(
                        users = users.filter { it.uid != userRepository.currentUid },
                        isLoading = false,
                        endReached = users.size < pageSize
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load users"
                    )
                }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || state.endReached) return

        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMore = true)
            userRepository.getUsersPage(pageSize, lastSnapshot)
                .onSuccess { (newUsers, lastDoc) ->
                    lastSnapshot = lastDoc ?: lastSnapshot
                    _uiState.value = _uiState.value.copy(
                        users = _uiState.value.users + newUsers.filter { it.uid != userRepository.currentUid },
                        isLoadingMore = false,
                        endReached = newUsers.size < pageSize
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingMore = false,
                        error = e.message
                    )
                }
        }
    }

    fun upvoteUser(targetUid: String) {
        viewModelScope.launch {
            userRepository.upvoteUser(targetUid)
        }
    }

    fun downvoteUser(targetUid: String) {
        viewModelScope.launch {
            userRepository.downvoteUser(targetUid)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
