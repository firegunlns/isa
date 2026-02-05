package com.industry.assistant.data.api

import com.industry.assistant.data.model.ChatRequest
import com.industry.assistant.data.model.ChatResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ChatApi {
    @POST("chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}
