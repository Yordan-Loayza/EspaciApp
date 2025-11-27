package com.example.espaciapp.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.espaciapp.data.model.ParkingSpace
import com.example.espaciapp.data.repository.ParkingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar el estado de los espacios de estacionamiento
 * Maneja la comunicación con el ESP32 y el estado de la UI
 */
class ParkingViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = ParkingRepository()
    private val TAG = "ParkingViewModel"
    
    // SharedPreferences para guardar la IP
    private val prefs = application.getSharedPreferences("EspaciAppPrefs", Context.MODE_PRIVATE)
    
    // Job para controlar el polling
    private var pollingJob: Job? = null
    
    // Estado de los espacios de estacionamiento
    private val _parkingSpaces = MutableStateFlow<List<ParkingSpace>>(
        listOf(ParkingSpace("A-1", true, 0, 0)) // Espacio por defecto
    )
    val parkingSpaces: StateFlow<List<ParkingSpace>> = _parkingSpaces.asStateFlow()
    
    // Estado de conexión
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    
    // IP del ESP32
    private val _esp32Ip = MutableStateFlow("")
    val esp32Ip: StateFlow<String> = _esp32Ip.asStateFlow()
    
    // Mensaje de error
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    init {
        // Cargar IP guardada
        val savedIp = prefs.getString("esp32_ip", "192.168.43.189") ?: "192.168.43.189"
        _esp32Ip.value = savedIp
        repository.updateEsp32Ip(savedIp)
        
        Log.d(TAG, "Iniciando con IP: $savedIp")
        
        // Iniciar polling automáticamente
        startPolling()
    }
    
    /**
     * Inicia el polling continuo del estado del ESP32
     */
    fun startPolling() {
        // Cancelar polling anterior si existe
        pollingJob?.cancel()
        
        Log.d(TAG, "Iniciando polling a: ${repository.getCurrentIp()}")
        
        pollingJob = viewModelScope.launch {
            repository.getParkingSpaceStatus().collect { result ->
                result.onSuccess { parkingSpace ->
                    // Actualizar lista de espacios con datos reales
                    _parkingSpaces.value = listOf(parkingSpace)
                    _isConnected.value = true
                    _errorMessage.value = null
                    
                    Log.d(TAG, "✅ UI actualizada: ${parkingSpace.id} - " +
                            "${if (parkingSpace.isAvailable) "LIBRE" else "OCUPADO"} - " +
                            "${parkingSpace.distance}cm" +
                            if (!parkingSpace.isAvailable) " - ${parkingSpace.getFormattedOccupiedTime()}" else "")
                    
                }.onFailure { error ->
                    _isConnected.value = false
                    _errorMessage.value = error.message ?: "Error de conexión"
                    
                    // Mantener espacio por defecto visible cuando hay error
                    if (_parkingSpaces.value.isEmpty()) {
                        _parkingSpaces.value = listOf(ParkingSpace("A-1", true, 0, 0))
                    }
                    
                    Log.e(TAG, "❌ Error: ${error.message}")
                }
            }
        }
    }
    
    /**
     * Actualiza la IP del ESP32
     */
    fun updateEsp32Ip(ip: String) {
        _esp32Ip.value = ip
        repository.updateEsp32Ip(ip)
        
        // Guardar en SharedPreferences
        prefs.edit().putString("esp32_ip", ip).apply()
        
        Log.d(TAG, "💾 IP guardada: $ip")
        Log.d(TAG, "🔄 Reiniciando polling con nueva IP...")
        
        // Reiniciar polling con nueva IP
        startPolling()
    }
    
    /**
     * Prueba la conexión con el ESP32
     */
    fun testConnection() {
        viewModelScope.launch {
            Log.d(TAG, "🔍 Probando conexión a: ${repository.getCurrentIp()}")
            val result = repository.getParkingSpaceStatusOnce()
            result.onSuccess { parkingSpace ->
                _parkingSpaces.value = listOf(parkingSpace)
                _isConnected.value = true
                _errorMessage.value = null
                Log.d(TAG, "✅ Conexión exitosa - Espacio: ${parkingSpace.id}, Estado: ${if (parkingSpace.isAvailable) "LIBRE" else "OCUPADO"}")
            }.onFailure { error ->
                _isConnected.value = false
                _errorMessage.value = "No se pudo conectar: ${error.message}"
                Log.e(TAG, "❌ Conexión fallida: ${error.message}")
            }
        }
    }
    
    /**
     * Limpia el mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
