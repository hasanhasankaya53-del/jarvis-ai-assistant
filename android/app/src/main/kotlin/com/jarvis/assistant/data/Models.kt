package com.jarvis.assistant.data

enum class Role { USER, ASSISTANT }

data class ChatMessage(
    val role: Role,
    val text: String,
    val detail: String = "",
    val at: String = "",
)

data class ServerState(
    val messages: List<ChatMessage>,
    val demoMode: Boolean,
    val brainName: String,
    val model: String,
)

data class MemoryItem(val id: String, val text: String, val at: String)

data class ProfileData(val profileText: String, val memory: List<MemoryItem>)

data class ChatResult(val reply: ChatMessage, val meeting: Boolean = false)
