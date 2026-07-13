package com.evchargenext.app.data.model

data class StationImage(
    val stationId: String,
    val imageUrls: List<String>,
    val contributorIds: List<String>,
    val timestamps: List<Long>,
    val primaryImageUrl: String = ""
) {
    companion object {
        fun empty(stationId: String) = StationImage(stationId, emptyList(), emptyList(), emptyList())
    }
}

data class ChatMessage(
    val id: String = "",
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val senderPhotoUrl: String = "",
    val text: String,
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: MessageType = MessageType.TEXT,
    val readBy: List<String> = emptyList()
)

enum class MessageType { TEXT, IMAGE, LOCATION, STATION_SHARE, SYSTEM }

data class Conversation(
    val id: String,
    val participantIds: List<String>,
    val participantNames: Map<String, String>,
    val participantPhotos: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0,
    val lastMessageSenderId: String = "",
    val unreadCount: Map<String, Int> = emptyMap(),
    val stationContext: StationContext? = null,
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupPhotoUrl: String = ""
)

data class StationContext(
    val stationId: String,
    val stationName: String,
    val stationNetwork: String
)

data class UserConnection(
    val id: String = "",
    val requesterId: String,
    val requesterName: String,
    val requesterPhotoUrl: String = "",
    val recipientId: String,
    val status: ConnectionStatus = ConnectionStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis(),
    val connectionType: ConnectionType = ConnectionType.FRIEND
)

enum class ConnectionStatus { PENDING, ACCEPTED, BLOCKED, DECLINED }
enum class ConnectionType { FRIEND, MECHANIC, SHOWROOM, EV_OWNER, FOLLOWING }

data class UserPresence(
    val userId: String,
    val isOnline: Boolean,
    val lastSeen: Long = System.currentTimeMillis(),
    val currentStationId: String = "",
    val statusMessage: String = ""
)
