package com.evchargenext.app.data.repository

import com.evchargenext.app.data.model.ChatMessage
import com.evchargenext.app.data.model.ConnectionType
import com.evchargenext.app.data.model.Conversation
import com.evchargenext.app.data.model.UserConnection
import com.evchargenext.app.data.model.UserPresence
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.data.remote.CreateConnectionRequest
import com.evchargenext.app.data.remote.CreateConversationRequest
import com.evchargenext.app.data.remote.PresenceRequest
import com.evchargenext.app.data.remote.SendMessageRequest
import com.evchargenext.app.data.remote.SocketManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MessageRepository {
    private val api = ApiClient.apiService

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())

    fun getConversationsFlow(): Flow<List<Conversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())

    fun getMessagesFlow(conversationId: String): Flow<List<ChatMessage>> {
        return _messages.asStateFlow()
    }

    private val _connections = MutableStateFlow<List<UserConnection>>(emptyList())

    fun getConnectionsFlow(): Flow<List<UserConnection>> = _connections.asStateFlow()

    suspend fun loadConversations() {
        try {
            val response = api.getConversations()
            if (response.isSuccessful) {
                _conversations.value = response.body()?.conversations ?: emptyList()
            }
        } catch (_: Exception) {}
    }

    suspend fun loadMessages(conversationId: String) {
        try {
            val response = api.getMessages(conversationId)
            if (response.isSuccessful) {
                _messages.value = response.body()?.messages ?: emptyList()
            }
        } catch (_: Exception) {}
    }

    suspend fun sendMessage(conversationId: String, message: ChatMessage) {
        try {
            val request = SendMessageRequest(text = message.text)
            val response = api.sendMessage(conversationId, request)
            if (response.isSuccessful) {
                SocketManager.sendMessage(conversationId, message)
                loadMessages(conversationId)
                loadConversations()
            }
        } catch (_: Exception) {}
    }

    suspend fun createOrGetConversation(otherUserId: String, otherUserName: String, otherUserPhoto: String = ""): String {
        return try {
            val request = CreateConversationRequest(otherUserId, otherUserName, otherUserPhoto)
            val response = api.createConversation(request)
            if (response.isSuccessful) {
                val convo = response.body()?.conversation
                convo?.id ?: ""
            } else ""
        } catch (_: Exception) { "" }
    }

    suspend fun sendConnectionRequest(recipientId: String, type: ConnectionType) {
        try {
            api.createConnection(CreateConnectionRequest(recipientId, type.name))
            loadConnections()
        } catch (_: Exception) {}
    }

    suspend fun loadConnections() {
        try {
            val response = api.getConnections()
            if (response.isSuccessful) {
                _connections.value = response.body()?.connections ?: emptyList()
            }
        } catch (_: Exception) {}
    }

    suspend fun updatePresence(isOnline: Boolean, stationId: String = "", statusMsg: String = "") {
        try {
            api.updatePresence(PresenceRequest(isOnline, stationId, statusMsg))
        } catch (_: Exception) {}
    }

    private val _presence = MutableStateFlow<UserPresence?>(null)

    fun getPresenceFlow(userId: String): Flow<UserPresence?> {
        return _presence.asStateFlow()
    }

    suspend fun loadPresence(userId: String) {
        try {
            val response = api.getPresence(userId)
            if (response.isSuccessful) {
                _presence.value = response.body()?.presence
            }
        } catch (_: Exception) {}
    }
}
