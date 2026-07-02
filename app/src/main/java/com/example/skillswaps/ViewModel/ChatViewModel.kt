package com.example.skillswaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillswaps.ChatLogic.ChatMessage
import com.example.skillswaps.ChatLogic.ChatRepository
import com.example.skillswaps.data.repository.UserRepository
import com.example.skillswaps.dataclasses.User
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatUiState(
    val currentUser: User? = null,
    val otherUser: User? = null,
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ChatViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    fun loadChat(receiverUid: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val currentUserResult = userRepository.getCurrentUser()
            val otherUserResult = userRepository.getUserById(receiverUid)

            if (currentUserResult.isSuccess && otherUserResult.isSuccess) {
                val currentUser = currentUserResult.getOrThrow()
                val otherUser = otherUserResult.getOrThrow()

                _uiState.value = _uiState.value.copy(
                    currentUser = currentUser,
                    otherUser = otherUser,
                    isLoading = false
                )

                // Start observing messages
                listenerRegistration?.remove()
                listenerRegistration = ChatRepository.observeChat(
                    currentUser.uid, otherUser.uid
                ) { messages ->
                    _uiState.value = _uiState.value.copy(messages = messages)
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load chat participants"
                )
            }
        }
    }

    fun sendMessage(text: String) {
        val state = _uiState.value
        val currentUser = state.currentUser ?: return
        val otherUser = state.otherUser ?: return

        if (text.isBlank()) return

        // Optimistic UI update
        val optimisticMessage = ChatMessage(currentUser.uid, text.trim(), System.currentTimeMillis())
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + optimisticMessage
        )

        ChatRepository.sendMessage(currentUser.uid, otherUser.uid, text.trim())
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to send message"
                )
            }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
