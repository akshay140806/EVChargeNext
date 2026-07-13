package com.evchargenext.app.data.remote

import com.evchargenext.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

data class AuthRequest(val name: String? = null, val email: String? = null, val phone: String? = null, val password: String, val carModel: String? = null, val carBrand: String? = null, val currentPassword: String? = null, val newPassword: String? = null)
data class AuthResponse(val user: AppUser, val token: String)
data class UserResponse(val user: AppUser)
data class StationsResponse(val stations: List<ChargingStation>)
data class CitiesResponse(val cities: List<String>)
data class NetworksResponse(val networks: List<String>)
data class CrowdBroadcastRequest(val stationId: String, val message: String)
data class SuccessResponse(val success: Boolean, val message: String? = null)
data class ExpensesResponse(val expenses: List<ExpenseRecord>, val summary: ExpenseSummaryDto? = null)
data class ExpenseSummaryDto(val weeklyTotal: Double, val monthlyTotal: Double, val yearlyTotal: Double, val weeklyCount: Int, val monthlyCount: Int, val yearlyCount: Int)
data class ConversationsResponse(val conversations: List<Conversation>)
data class ConversationResponse(val conversation: Conversation)
data class CreateConversationRequest(val participantId: String, val participantName: String, val participantPhoto: String? = null)
data class MessagesResponse(val messages: List<ChatMessage>)
data class MessageResponse(val message: ChatMessage)
data class SendMessageRequest(val text: String, val messageType: String? = "TEXT")
data class ConnectionsResponse(val connections: List<UserConnection>)
data class CreateConnectionRequest(val recipientId: String, val connectionType: String)
data class ConnectionResponse(val connection: UserConnection)
data class PresenceRequest(val isOnline: Boolean, val currentStationId: String? = null, val statusMessage: String? = null)
data class PresenceResponse(val presence: UserPresence? = null)
data class PortUpdateRequest(val availablePorts: Int)
data class ExpenseRequest(val stationId: String? = null, val stationName: String? = null, val network: String? = null, val energyKwh: Double? = null, val costRs: Double, val category: String? = "charging")
data class ExpenseResponse(val expense: ExpenseRecord)

interface ApiService {
    // Auth
    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @GET("auth/profile")
    suspend fun getProfile(): Response<UserResponse>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: Map<String, String>): Response<UserResponse>

    @PUT("auth/password")
    suspend fun changePassword(@Body request: AuthRequest): Response<SuccessResponse>

    @DELETE("auth/account")
    suspend fun deleteAccount(): Response<SuccessResponse>

    // Stations
    @GET("stations")
    suspend fun getStations(@Query("city") city: String? = null, @Query("type") type: String? = null, @Query("network") network: String? = null): Response<StationsResponse>

    @GET("stations/cities")
    suspend fun getCities(): Response<CitiesResponse>

    @GET("stations/networks")
    suspend fun getNetworks(): Response<NetworksResponse>

    @POST("stations/broadcast")
    suspend fun broadcastCrowdStatus(@Body request: CrowdBroadcastRequest): Response<SuccessResponse>

    @PUT("stations/{id}/ports")
    suspend fun updatePortStatus(@Path("id") stationId: String, @Body request: PortUpdateRequest): Response<SuccessResponse>

    // Expenses
    @GET("expenses")
    suspend fun getExpenses(): Response<ExpensesResponse>

    @POST("expenses")
    suspend fun addExpense(@Body request: ExpenseRequest): Response<ExpenseResponse>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") expenseId: String): Response<SuccessResponse>

    // Social - Conversations
    @GET("social/conversations")
    suspend fun getConversations(): Response<ConversationsResponse>

    @POST("social/conversations")
    suspend fun createConversation(@Body request: CreateConversationRequest): Response<ConversationResponse>

    // Social - Messages
    @GET("social/conversations/{id}/messages")
    suspend fun getMessages(@Path("id") conversationId: String): Response<MessagesResponse>

    @POST("social/conversations/{id}/messages")
    suspend fun sendMessage(@Path("id") conversationId: String, @Body request: SendMessageRequest): Response<MessageResponse>

    // Social - Connections
    @GET("social/connections")
    suspend fun getConnections(): Response<ConnectionsResponse>

    @POST("social/connections")
    suspend fun createConnection(@Body request: CreateConnectionRequest): Response<ConnectionResponse>

    // Social - Presence
    @PUT("social/presence")
    suspend fun updatePresence(@Body request: PresenceRequest): Response<SuccessResponse>

    @GET("social/presence/{userId}")
    suspend fun getPresence(@Path("userId") userId: String): Response<PresenceResponse>
}
