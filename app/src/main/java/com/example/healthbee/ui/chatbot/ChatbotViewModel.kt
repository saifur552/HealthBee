package com.example.healthbee.ui.chatbot

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthbee.networking.ChatMessage
import com.example.healthbee.networking.ChatRequest
import com.example.healthbee.networking.OpenRouterApiService
import kotlinx.coroutines.launch

class ChatbotViewModel : ViewModel() {

    private val apiService = OpenRouterApiService.create()

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> get() = _messages

    private val conversationHistory = mutableListOf<ChatMessage>()

    init {
        // Add a default welcome message
        conversationHistory.add(ChatMessage("assistant", "Hello! I'm your HealthBee assistant. Please note, I am not a medical professional. How can I help you today?"))
        _messages.value = conversationHistory.toList()
    }

    fun sendMessage(text: String) {
        val userMessage = ChatMessage("user", text)
        conversationHistory.add(userMessage)
        val typingMessage = ChatMessage("assistant", "...")
        conversationHistory.add(typingMessage)
        _messages.value = conversationHistory.toList()

        viewModelScope.launch {
            try {
                val request = ChatRequest(messages = conversationHistory.dropLast(1))
                val response = apiService.getChatCompletion(request = request)

                conversationHistory.removeLast()
                if (response.isSuccessful && response.body() != null) {
                    val aiMessage = response.body()!!.choices.first().message
                    conversationHistory.add(aiMessage)
                } else {
                    conversationHistory.add(ChatMessage("assistant", "Sorry, I encountered an error."))
                }
            } catch (e: Exception) {
                conversationHistory.removeLast()
                conversationHistory.add(ChatMessage("assistant", "Sorry, I couldn't connect. Please check your internet."))
            }
            _messages.value = conversationHistory.toList()
        }
    }
}