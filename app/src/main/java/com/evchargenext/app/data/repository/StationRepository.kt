package com.evchargenext.app.data.repository

import com.evchargenext.app.data.model.ChargingStation
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.data.remote.StationsResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StationRepository {

    private val _stations = MutableStateFlow<List<ChargingStation>>(emptyList())
    val stations: StateFlow<List<ChargingStation>> = _stations

    private val _cities = MutableStateFlow<List<String>>(listOf("All"))
    val cities: StateFlow<List<String>> = _cities

    private val _networks = MutableStateFlow<List<String>>(listOf("All"))
    val networks: StateFlow<List<String>> = _networks

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    suspend fun fetchStations(city: String? = null, type: String? = null, network: String? = null) {
        _isLoading.value = true
        _error.value = null
        try {
            val response = ApiClient.apiService.getStations(city, type, network)
            if (response.isSuccessful) {
                val data = response.body()
                _stations.value = data?.stations ?: emptyList()
            } else {
                _error.value = "Failed to load stations: ${response.code()}"
                _stations.value = emptyList()
            }
        } catch (e: Exception) {
            _error.value = e.message ?: "Network error"
            _stations.value = emptyList()
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun fetchCities() {
        try {
            val response = ApiClient.apiService.getCities()
            if (response.isSuccessful) {
                val data = response.body()
                _cities.value = data?.cities ?: listOf("All")
            }
        } catch (e: Exception) {
            _cities.value = listOf("All")
        }
    }

    suspend fun fetchNetworks() {
        try {
            val response = ApiClient.apiService.getNetworks()
            if (response.isSuccessful) {
                val data = response.body()
                _networks.value = data?.networks ?: listOf("All")
            }
        } catch (e: Exception) {
            _networks.value = listOf("All")
        }
    }

    fun getAllStations(): List<ChargingStation> = _stations.value
}