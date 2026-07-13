package com.evchargenext.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evchargenext.app.data.model.ChargingStation
import com.evchargenext.app.data.model.StationStatus
import com.evchargenext.app.data.model.StationType
import com.evchargenext.app.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val stations: List<ChargingStation> = emptyList(),
    val selectedTab: StationType = StationType.City,
    val selectedCity: String = "All",
    val selectedNetwork: String = "All",
    val isLoading: Boolean = true
)

class DashboardViewModel : ViewModel() {
    private val repository = StationRepository()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    val stations: StateFlow<List<ChargingStation>> = repository.getStationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(StationType.City)
    val selectedTab: StateFlow<StationType> = _selectedTab.asStateFlow()

    private val _selectedCity = MutableStateFlow("All")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _selectedNetwork = MutableStateFlow("All")
    val selectedNetwork: StateFlow<String> = _selectedNetwork.asStateFlow()

    val filteredStations: StateFlow<List<ChargingStation>> = combine(
        stations, _selectedTab, _selectedCity, _selectedNetwork
    ) { all, tab, city, network ->
        all.filter { s ->
            s.type == tab &&
            (city == "All" || s.city == city) &&
            (network == "All" || s.network == network)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cities: StateFlow<List<String>> = stations.combine(_selectedTab) { all, _ ->
        listOf("All") + all.map { it.city }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val networks: StateFlow<List<String>> = stations.combine(_selectedTab) { all, _ ->
        listOf("All") + all.map { it.network }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val totalAvailablePorts: StateFlow<Int> = filteredStations.combine(stations) { filtered, _ ->
        filtered.sumOf { it.availablePorts }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.loadStations()
            repository.loadMetadata()
            stations.collect { all ->
                _uiState.value = _uiState.value.copy(
                    stations = all,
                    isLoading = false
                )
            }
        }
        viewModelScope.launch {
            repository.getCrowdUpdatesFlow().collect {}
        }
    }

    fun setTab(tab: StationType) { _selectedTab.value = tab }
    fun setCity(city: String) { _selectedCity.value = city }
    fun setNetwork(network: String) { _selectedNetwork.value = network }

    fun broadcastStatus(stationId: String, message: String, author: String) {
        viewModelScope.launch {
            repository.broadcastCrowdStatus(stationId, message, author)
        }
    }

    fun updateStationStatus(stationId: String, status: StationStatus) {
        viewModelScope.launch {
            when (status) {
                StationStatus.OCCUPIED -> repository.updatePortStatus(stationId, 0, stations.value.find { it.id == stationId }?.totalPorts ?: 2)
                StationStatus.COMPLETING_SOON -> repository.updatePortStatus(stationId, 1, stations.value.find { it.id == stationId }?.totalPorts ?: 2)
                StationStatus.AVAILABLE -> repository.updatePortStatus(stationId, stations.value.find { it.id == stationId }?.totalPorts ?: 2, stations.value.find { it.id == stationId }?.totalPorts ?: 2)
            }
        }
    }
}
