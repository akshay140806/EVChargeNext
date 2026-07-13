package com.evchargenext.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evchargenext.app.data.model.ChatMessage
import com.evchargenext.app.data.model.Conversation
import com.evchargenext.app.data.model.UserConnection
import com.evchargenext.app.data.model.UserPresence
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.data.remote.SocketManager
import com.evchargenext.app.data.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {
    private val repository = MessageRepository()

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val currentMessages: StateFlow<List<ChatMessage>> = _currentMessages.asStateFlow()

    private val _connections = MutableStateFlow<List<UserConnection>>(emptyList())
    val connections: StateFlow<List<UserConnection>> = _connections.asStateFlow()

    private val _currentConversationId = MutableStateFlow<String>("")
    val currentConversationId: StateFlow<String> = _currentConversationId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.loadConversations()
            repository.getConversationsFlow().collect { _conversations.value = it }
        }
        viewModelScope.launch {
            repository.loadConnections()
            repository.getConnectionsFlow().collect { _connections.value = it }
        }
    }

    fun openConversation(conversationId: String) {
        _currentConversationId.value = conversationId
        SocketManager.joinConversation(conversationId)
        viewModelScope.launch {
            repository.loadMessages(conversationId)
            repository.getMessagesFlow(conversationId).collect { _currentMessages.value = it }
        }
    }

    fun sendMessage(text: String) {
        val convId = _currentConversationId.value
        if (convId.isBlank()) return
        viewModelScope.launch {
            val msg = ChatMessage(
                conversationId = convId,
                senderId = ApiClient.getToken() ?: "user",
                senderName = "Me",
                text = text
            )
            repository.sendMessage(convId, msg)
        }
    }

    suspend fun startChat(otherUserId: String, otherUserName: String, otherUserPhoto: String = "") {
        val convId = repository.createOrGetConversation(otherUserId, otherUserName, otherUserPhoto)
        if (convId.isNotBlank()) openConversation(convId)
    }

    suspend fun sendConnectionRequest(userId: String, type: com.evchargenext.app.data.model.ConnectionType) {
        repository.sendConnectionRequest(userId, type)
    }

    fun getPresence(userId: String) = repository.getPresenceFlow(userId)
}
