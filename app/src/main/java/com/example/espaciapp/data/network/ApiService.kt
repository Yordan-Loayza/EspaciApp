package com.example.espaciapp.data.network

import retrofit2.http.GET
import retrofit2.Response

/**
 * Interface Retrofit para comunicación con ESP32
 * Endpoint base: http://[IP_DEL_ESP32]/
 */
interface ApiService {
    
    /**
     * Obtiene el estado actual del sensor de estacionamiento
     * Endpoint: GET /status
     * 
     * @return Respuesta con datos del sensor en formato JSON
     */
    @GET("status")
    suspend fun getParkingStatus(): Response<SensorResponse>
}

/**
 * Modelo de respuesta del ESP32
 * Corresponde al JSON devuelto por el endpoint /status
 */
data class SensorResponse(
    val isAvailable: Boolean,    // true = espacio libre, false = ocupado
    val distance: Float,          // Distancia medida en cm
    val timestamp: Long,          // Timestamp en milisegundos
    val spaceId: String           // ID del espacio (ej: "A-1")
)
