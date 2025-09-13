package com.example.mychat.ui.screens

import android.content.ContentValues.TAG
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mychat.Message
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class ChatViewModel : ViewModel() {
    data class ChatUiState(
        val messages: List<Message>,
        val user: String = "user123456"
    )

    private val _uiState = MutableStateFlow(ChatUiState(listOf()))

    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = "gemini-2.5-flash",
            systemInstruction = Content.Builder().text("Vorbeste ca un tech guru.").build()
        )


    init {
        sendChatQuery("")
    }

    fun sendChatQuery(
        query: String
    ) {
        if (query.isBlank()) return

        viewModelScope.launch {
            val queryMessage = Message(
                text = query,
                author = _uiState.value.user,
            )
            _uiState.update { currentState ->
                currentState.copy(
                    messages = currentState.messages + queryMessage
                )
            }
            val responseMessage = Message(
                text = model.generateContent(query).text ?: "Error",
                author = "Gemini 2.5-Flash",
            )
            _uiState.update { currentState ->
                currentState.copy(
                    messages = currentState.messages + responseMessage
                )
            }
        }
    }


    fun switchUser(
        user: String
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                user = user
            )
        }
    }
}