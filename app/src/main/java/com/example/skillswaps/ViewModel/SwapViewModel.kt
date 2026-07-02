package com.example.skillswaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillswaps.data.repository.UserRepository
import com.example.skillswaps.dataclasses.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SwapUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionResult: String? = null
)

class SwapViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _requestsState = MutableStateFlow(SwapUiState())
    val requestsState: StateFlow<SwapUiState> = _requestsState.asStateFlow()

    private val _swapDoneState = MutableStateFlow(SwapUiState())
    val swapDoneState: StateFlow<SwapUiState> = _swapDoneState.asStateFlow()

    private val _friendRequestsState = MutableStateFlow(SwapUiState())
    val friendRequestsState: StateFlow<SwapUiState> = _friendRequestsState.asStateFlow()

    private val _likedUsersState = MutableStateFlow(SwapUiState())
    val likedUsersState: StateFlow<SwapUiState> = _likedUsersState.asStateFlow()

    fun loadRequestsReceived() {
        viewModelScope.launch {
            _requestsState.value = SwapUiState(isLoading = true)
            userRepository.getRequestReceivedList()
                .onSuccess { ids ->
                    userRepository.getUsersFromIds(ids)
                        .onSuccess { users ->
                            _requestsState.value = SwapUiState(users = users)
                        }
                        .onFailure { e ->
                            _requestsState.value = SwapUiState(error = e.message)
                        }
                }
                .onFailure { e ->
                    _requestsState.value = SwapUiState(error = e.message)
                }
        }
    }

    fun acceptSwapRequest(targetUid: String) {
        viewModelScope.launch {
            userRepository.acceptSwapRequest(targetUid)
                .onSuccess {
                    // Remove from list and show result
                    _requestsState.value = _requestsState.value.copy(
                        users = _requestsState.value.users.filter { it.uid != targetUid },
                        actionResult = "Swap request accepted!"
                    )
                }
                .onFailure { e ->
                    _requestsState.value = _requestsState.value.copy(
                        error = e.message ?: "Failed to accept request"
                    )
                }
        }
    }

    fun loadSwapDone() {
        viewModelScope.launch {
            _swapDoneState.value = SwapUiState(isLoading = true)
            userRepository.getSwapDoneList()
                .onSuccess { ids ->
                    userRepository.getUsersFromIds(ids)
                        .onSuccess { users ->
                            _swapDoneState.value = SwapUiState(users = users)
                        }
                        .onFailure { e ->
                            _swapDoneState.value = SwapUiState(error = e.message)
                        }
                }
                .onFailure { e ->
                    _swapDoneState.value = SwapUiState(error = e.message)
                }
        }
    }

    fun loadFriendRequests() {
        viewModelScope.launch {
            _friendRequestsState.value = SwapUiState(isLoading = true)
            userRepository.getFriendRequestsList()
                .onSuccess { ids ->
                    userRepository.getUsersByIds(ids)
                        .onSuccess { users ->
                            _friendRequestsState.value = SwapUiState(users = users)
                        }
                        .onFailure { e ->
                            _friendRequestsState.value = SwapUiState(error = e.message)
                        }
                }
                .onFailure { e ->
                    _friendRequestsState.value = SwapUiState(error = e.message)
                }
        }
    }

    fun loadLikedUsers() {
        viewModelScope.launch {
            _likedUsersState.value = SwapUiState(isLoading = true)
            userRepository.getLikedUserIds()
                .onSuccess { ids ->
                    if (ids.isEmpty()) {
                        _likedUsersState.value = SwapUiState(users = emptyList())
                        return@launch
                    }
                    userRepository.getUsersByIds(ids)
                        .onSuccess { users ->
                            // Preserve order from IDs list
                            val ordered = ids.mapNotNull { id -> users.find { it.uid == id } }
                            _likedUsersState.value = SwapUiState(users = ordered)
                        }
                        .onFailure { e ->
                            _likedUsersState.value = SwapUiState(error = e.message)
                        }
                }
                .onFailure { e ->
                    _likedUsersState.value = SwapUiState(error = e.message)
                }
        }
    }

    fun clearActionResult() {
        _requestsState.value = _requestsState.value.copy(actionResult = null)
        _swapDoneState.value = _swapDoneState.value.copy(actionResult = null)
    }

    fun clearError() {
        _requestsState.value = _requestsState.value.copy(error = null)
        _swapDoneState.value = _swapDoneState.value.copy(error = null)
        _friendRequestsState.value = _friendRequestsState.value.copy(error = null)
        _likedUsersState.value = _likedUsersState.value.copy(error = null)
    }
}
