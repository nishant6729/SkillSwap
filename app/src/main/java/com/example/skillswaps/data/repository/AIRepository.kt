package com.example.skillswaps.data.repository

import com.example.skillswaps.ImageBackend.Constants
import com.example.skillswaps.ImageBackend.Content
import com.example.skillswaps.ImageBackend.GeminiRequest
import com.example.skillswaps.ImageBackend.Part
import com.example.skillswaps.ImageBackend.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository wrapping Gemini AI API for chat and recommendation features.
 */
class AIRepository {

    data class ChatMessage(
        val role: String,   // "user" or "model"
        val text: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    private val conversationHistory = mutableListOf<ChatMessage>()

    private val systemPrompt = """
        You are SkillSwap AI Assistant — a friendly, knowledgeable helper embedded in the SkillSwap platform.
        SkillSwap is a mobile app where users exchange skills with each other.
        
        Your capabilities:
        - Help users discover skills to learn or teach
        - Suggest complementary skills based on their profile
        - Provide learning tips and resources
        - Help write better profile descriptions
        - Answer questions about how SkillSwap works
        
        Keep responses concise, friendly, and actionable. Use emojis sparingly.
        If a user asks something unrelated, gently redirect to skill-related topics.
    """.trimIndent()

    fun getConversationHistory(): List<ChatMessage> = conversationHistory.toList()

    fun clearHistory() {
        conversationHistory.clear()
    }

    suspend fun sendMessage(userMessage: String): Result<String> = runCatching {
        withContext(Dispatchers.IO) {
            conversationHistory.add(ChatMessage("user", userMessage))

            // Build the request with conversation context
            val parts = mutableListOf<Part>()
            parts.add(Part(text = systemPrompt))

            // Add conversation history for context
            conversationHistory.takeLast(10).forEach { msg ->
                parts.add(Part(text = "${msg.role}: ${msg.text}"))
            }

            val request = GeminiRequest(
                contents = listOf(Content(parts = parts))
            )

            val response = RetrofitClient.geminiTextApi.generateContent(
                apiKey = Constants.GEMINI_API_KEY,
                request = request
            )

            if (response.isSuccessful) {
                val responseText = response.body()
                    ?.candidates
                    ?.firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text
                    ?: "I'm sorry, I couldn't generate a response. Please try again."

                conversationHistory.add(ChatMessage("model", responseText))
                responseText
            } else {
                throw Exception("API call failed: ${response.code()} ${response.message()}")
            }
        }
    }

    suspend fun getSkillRecommendations(
        currentSkills: List<String>,
        occupation: String
    ): Result<String> = runCatching {
        val prompt = """
            Based on a user who has skills in: ${currentSkills.joinToString(", ")}
            And works as: $occupation
            
            Suggest 5 complementary skills they should learn, with brief reasons.
            Format as a numbered list.
        """.trimIndent()
        sendMessage(prompt).getOrThrow()
    }

    suspend fun generateProfileSummary(
        name: String,
        skills: List<String>,
        occupation: String,
        experience: String
    ): Result<String> = runCatching {
        val prompt = """
            Write a compelling, professional 50-80 word profile description for:
            Name: $name
            Skills: ${skills.joinToString(", ")}
            Occupation: $occupation
            Experience: $experience
            
            Make it engaging and suitable for a skill-exchange platform. Don't use first person.
        """.trimIndent()
        sendMessage(prompt).getOrThrow()
    }
}
