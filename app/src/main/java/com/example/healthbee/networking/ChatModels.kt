package com.example.healthbee.networking

data class ChatRequest(
    val model: String = "openai/gpt-3.5-turbo", // You can change the model here
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val role: String, // "user" or "assistant"
    val content: String
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ChatMessage
)