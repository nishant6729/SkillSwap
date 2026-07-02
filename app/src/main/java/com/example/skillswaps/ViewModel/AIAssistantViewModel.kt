package com.example.skillswaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillswaps.data.repository.AIRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AIChatMessage(
    val role: String,     // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false
)

data class AIAssistantUiState(
    val messages: List<AIChatMessage> = emptyList(),
    val isTyping: Boolean = false,
    val error: String? = null
)

class AIAssistantViewModel(
    private val aiRepository: AIRepository = AIRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIAssistantUiState(
        messages = listOf(
            AIChatMessage(
                role = "assistant",
                text = "👋 Hi! I'm your SkillSwap AI Assistant. I can help you:\n\n" +
                        "• Discover new skills to learn\n" +
                        "• Get personalized recommendations\n" +
                        "• Write a compelling profile\n" +
                        "• Find the perfect swap partners\n\n" +
                        "What would you like help with?"
            )
        )
    ))
    val uiState: StateFlow<AIAssistantUiState> = _uiState.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = AIChatMessage(role = "user", text = text.trim())
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMessage,
            isTyping = true,
            error = null
        )

        viewModelScope.launch {
            aiRepository.sendMessage(text.trim())
                .onSuccess { response ->
                    val aiMessage = AIChatMessage(role = "assistant", text = response)
                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages + aiMessage,
                        isTyping = false
                    )
                }
                .onFailure { e ->
                    val errorMessage = AIChatMessage(
                        role = "assistant",
                        text = "I'm having trouble responding right now. Please try again in a moment. 🔄"
                    )
                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages + errorMessage,
                        isTyping = false,
                        error = e.message
                    )
                }
        }
    }

    fun getSkillRecommendations(skills: List<String>, occupation: String) {
        sendMessage("Based on my skills (${skills.joinToString(", ")}) and my work as $occupation, what skills should I learn next?")
    }

    fun generateProfileDescription(
        name: String,
        skills: List<String>,
        occupation: String,
        experience: String
    ) {
        sendMessage("Help me write a profile description. My name is $name, I know ${skills.joinToString(", ")}, I work as $occupation, and have $experience experience.")
    }

    fun clearConversation() {
        aiRepository.clearHistory()
        _uiState.value = AIAssistantUiState(
            messages = listOf(
                AIChatMessage(
                    role = "assistant",
                    text = "Conversation cleared! 🧹 How can I help you today?"
                )
            )
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
