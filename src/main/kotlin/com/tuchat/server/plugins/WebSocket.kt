package com.tuchat.server.plugins
import com.tuchat.server.data.*
import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Duration
val wsSessions = mutableListOf<WebSocketSession>()
val messagesHistory = mutableListOf<Message>()
var typingUserId: String? = null
fun Application.configureWebSockets() {
    install(WebSockets) { pingPeriod=Duration.ofSeconds(15); timeout=Duration.ofSeconds(15); maxFrameSize=Long.MAX_VALUE; masking=false }
    routing {
        webSocket("/ws") {
            val am = try { incoming.receiveDeserialized<String>() } catch(e:Exception) { close(CloseReason(CloseReason.Codes.VIOLATED_POLICY,"Auth")); return@webSocket }
            if(!am.startsWith("AUTH:")) { close(CloseReason(CloseReason.Codes.VIOLATED_POLICY,"Invalid")); return@webSocket }
            val tok = am.substring(5); val uid = activeSessions[tok]
            if(uid==null) { sendSerialized(Json.encodeToString(SocketEvent.ChatMessage(Message(senderId="", text="Token inválido")))); close(CloseReason(CloseReason.Codes.VIOLATED_POLICY,"Token")); return@webSocket }
            val uname = transaction { Users.select { Users.id eq uid }.single()[Users.username] }
            wsSessions.add(this)
            broadcastStatusUpdate()
            try {
                val recent = messagesHistory.takeLast(50)
                recent.forEach { sendSerialized(Json.encodeToString(SocketEvent.ChatMessage(it))) }
                for(f in incoming) { f as? Frame.Text ?: continue; val txt = f.readText()
                    try {
                        val event = Json.decodeFromString<SocketEvent>(txt)
                        when(event) {
                            is SocketEvent.TypingIndicator -> { typingUserId = if(event.isTyping) uname else null; broadcastStatusUpdate() }
                            is SocketEvent.ChatMessage -> {
                                val msg = event.message.copy(senderId=uname, status=MessageStatus.SENT)
                                messagesHistory.add(msg)
                                wsSessions.forEach { try { it.sendSerialized(Json.encodeToString(SocketEvent.ChatMessage(msg))) } catch(e:Exception) { wsSessions.remove(it) } }
                            }
                            else -> {}
                        }
                    } catch(e:Exception) {}
                }
            } catch(e:Exception) {} finally { wsSessions.remove(this); broadcastStatusUpdate() }
        }
    }
}
fun broadcastStatusUpdate() {
    val update = SocketEvent.UserStatusUpdate(onlineCount=wsSessions.size, typingUser=typingUserId)
    val json = Json.encodeToString(update)
    wsSessions.forEach { try { it.send(Frame.Text(json)) } catch(e:Exception) { wsSessions.remove(it) } }
}
