package com.industry.assistant.data.model

data class ChatRequest(
    val message: String,
    val industry: String = "general",
    val sessionId: String = ""
)

data class ChatResponse(
    val reply: String,
    val success: Boolean,
    val error: String? = null
)
