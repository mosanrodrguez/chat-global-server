package com.tuchat.server.data
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Serializable data class RegisterRequest(val username: String, val password: String)
@Serializable data class LoginRequest(val username: String, val password: String)
@Serializable data class AuthResponse(val token: String, val username: String, val success: Boolean)

@Serializable
data class Message(
    val id: String = java.util.UUID.randomUUID().toString(),
    val senderId: String,
    val text: String? = null,
    val type: MessageType = MessageType.TEXT,
    val mediaUrl: String? = null,
    val mediaSize: Long? = null,
    val fileName: String? = null,
    val duration: String? = null,
    val timestamp: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
    val replyTo: ReplyInfo? = null,
    var status: MessageStatus = MessageStatus.SENT
)

@Serializable enum class MessageType { TEXT, IMAGE, VIDEO, AUDIO, FILE }
@Serializable enum class MessageStatus { SCHEDULE, SENT, DELIVERED, READ }

@Serializable data class ReplyInfo(val messageId: String, val senderName: String, val previewText: String)

@Serializable
sealed class SocketEvent {
    @Serializable data class ChatMessage(val message: Message) : SocketEvent()
    @Serializable data class UserStatusUpdate(val onlineCount: Int, val typingUser: String? = null) : SocketEvent()
    @Serializable data class TypingIndicator(val userId: String, val isTyping: Boolean) : SocketEvent()
}
