package com.evchargenext.app.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class StationStatus { AVAILABLE, OCCUPIED, COMPLETING_SOON }

enum class StationType { City, Highway }

data class ChargingStation(
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val network: String,
    val totalPorts: Int,
    val availablePorts: Int,
    val chargers: List<Charger>,
    val amenities: List<String>,
    val rating: Double,
    val lat: Double,
    val lng: Double,
    val type: StationType = StationType.City,
    val stationStatus: StationStatus = if (availablePorts > 0) StationStatus.AVAILABLE else StationStatus.OCCUPIED,
    val crowdStatus: String = "",
    val crowdTimestamp: Long = 0L,
    val crowdAuthor: String = ""
)

data class Charger(val power: String, val price: String)

data class ExpenseRecord(
    val id: String = "",
    val userId: String = "",
    val stationId: String = "",
    val stationName: String = "",
    val network: String = "",
    val energyKwh: Double = 0.0,
    val costRs: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "charging"
)

data class UserState(
    val isLoggedIn: Boolean = false,
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val carModel: String = "",
    val carBrand: String = ""
)

data class ChargingNetwork(
    val id: String,
    val name: String,
    val emoji: String,
    val stationCount: String,
    val description: String,
    val color: Long
)

data class ServiceCenter(
    val id: String,
    val name: String,
    val brand: String,
    val city: String,
    val address: String,
    val phone: String,
    val hours: String,
    val services: List<String>,
    val lat: Double,
    val lng: Double
)

data class CommunityContact(
    val id: String,
    val name: String,
    val role: String,
    val phone: String,
    val category: ContactCategory,
    val city: String,
    val available: Boolean = true
)

enum class ContactCategory { Mechanic, ShowroomStaff, EVOwner }

data class TripResult(
    val from: String,
    val to: String,
    val distanceKm: Int,
    val durationMin: Int,
    val estimatedCostRs: Int,
    val batteryAfter: Int,
    val energyKwh: Int,
    val stops: List<ChargingStop>
)

data class ChargingStop(
    val stationName: String,
    val distanceFromStartKm: Int,
    val chargeTimeMin: Int,
    val costRs: Int
)

data class CommunityPost(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhone: String = "",
    val authorPhotoUrl: String = "",
    val authorRole: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val likes: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "General"
)

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val aadhaarVerified: Boolean = false,
    val carModel: String = "",
    val carBrand: String = "",
    val profilePhotoUrl: String = "",
    val licenseUrl: String = "",
    val rcUrl: String = "",
    val verified: Boolean = false
)
