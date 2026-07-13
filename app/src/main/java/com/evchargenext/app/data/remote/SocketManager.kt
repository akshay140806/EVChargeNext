package com.evchargenext.app.data.remote

import com.evchargenext.app.data.model.ChatMessage
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.json.JSONObject

object SocketManager {
    private const val SERVER_URL = "http://10.0.2.2:3000"
    private var socket: Socket? = null

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _newMessages = Channel<ChatMessage>(Channel.BUFFERED)
    val newMessages: Flow<ChatMessage> = _newMessages.receiveAsFlow()

    private val _typingUsers = MutableStateFlow<Map<String, String>>(emptyMap())
    val typingUsers: StateFlow<Map<String, String>> = _typingUsers.asStateFlow()

    fun connect(userId: String) {
        if (socket?.connected() == true) return
        try {
            socket = IO.socket(SERVER_URL)
            socket?.on(Socket.EVENT_CONNECT) {
                _connected.value = true
                socket?.emit("register", userId)
            }
            socket?.on(Socket.EVENT_DISCONNECT) {
                _connected.value = false
            }
            socket?.on("newMessage") { args ->
                if (args.isNotEmpty()) {
                    val data = args[0] as? JSONObject
                    data?.let {
                        val msg = ChatMessage(
                            id = it.optString("id", ""),
                            conversationId = it.optString("conversationId", ""),
                            senderId = it.optString("senderId", ""),
                            senderName = it.optString("senderName", ""),
                            senderPhotoUrl = it.optString("senderPhotoUrl", ""),
                            text = it.optString("text", ""),
                            timestamp = it.optLong("timestamp", System.currentTimeMillis())
                        )
                        _newMessages.trySend(msg)
                    }
                }
            }
            socket?.on("userTyping") { args ->
                if (args.isNotEmpty()) {
                    val data = args[0] as? JSONObject
                    data?.let {
                        val typing = _typingUsers.value.toMutableMap()
                        typing[data.optString("conversationId", "")] = data.optString("userId", "")
                        _typingUsers.value = typing
                    }
                }
            }
            socket?.connect()
        } catch (_: Exception) {}
    }

    fun joinConversation(conversationId: String) {
        socket?.emit("joinConversation", conversationId)
    }

    fun sendMessage(conversationId: String, message: ChatMessage) {
        val obj = JSONObject().apply {
            put("conversationId", conversationId)
            put("id", message.id)
            put("senderId", message.senderId)
            put("senderName", message.senderName)
            put("senderPhotoUrl", message.senderPhotoUrl)
            put("text", message.text)
            put("timestamp", message.timestamp)
        }
        socket?.emit("sendMessage", obj)
    }

    fun emitTyping(conversationId: String, userId: String) {
        val obj = JSONObject().apply {
            put("conversationId", conversationId)
            put("userId", userId)
        }
        socket?.emit("typing", obj)
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
        _connected.value = false
    }
}
