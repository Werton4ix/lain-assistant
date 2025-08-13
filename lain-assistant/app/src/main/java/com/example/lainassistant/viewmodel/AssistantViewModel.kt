package com.example.lainassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lainassistant.api.ChatRequest
import com.example.lainassistant.api.Message
import com.example.lainassistant.api.OpenAIService
import com.example.lainassistant.db.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

class AssistantViewModel : ViewModel() {
    private val openAIService = OpenAIService.create()

    private var chatHistory: MutableList<Message> = mutableListOf(
        Message("system", "You are Lain, a helpful Russian-speaking assistant.")
    )

    suspend fun sendMessage(userMessage: String): String = withContext(Dispatchers.IO) {
        chatHistory += Message("user", userMessage)
        val response = openAIService.getChatResponse(ChatRequest(messages = chatHistory))
        val aiResponse = response.choices.first().message.content
        chatHistory += Message("assistant", aiResponse)
        aiResponse
    }

    fun saveToDb(dbInsert: suspend (ChatMessage) -> Unit, userMessage: String, aiResponse: String) {
        viewModelScope.launch {
            dbInsert(ChatMessage(sender = "user", message = userMessage))
            dbInsert(ChatMessage(sender = "ai", message = aiResponse))
        }
    }
}