package com.example.espaciapp.data.repository

import android.util.Log
import com.example.espaciapp.data.model.ParkingSpace
import com.example.espaciapp.data.network.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException

/**
 * Repositorio para gestionar la comunicación con el ESP32
 * Proporciona un flujo continuo de datos del sensor
 */
class ParkingRepository {
    
    private val apiService = RetrofitClient.apiService
    private val TAG = "ParkingRepository"
    
    // Guardar el estado anterior para detectar cambios
    private var previousState: ParkingSpace? = null
    
    /**
     * Obtiene el estado del espacio de estacionamiento desde el ESP32
     * Realiza polling cada 2 segundos
     * 
     * @return Flow que emite el estado actualizado del espacio
     */
    fun getParkingSpaceStatus(): Flow<Result<ParkingSpace>> = flow {
        while (true) {
            try {
                val url = RetrofitClient.getBaseUrl() + "status"
                Log.d(TAG, "📡 Consultando: $url")
                
                val response = apiService.getParkingStatus()
                
                Log.d(TAG, "📥 Respuesta HTTP: ${response.code()}")
                
                if (response.isSuccessful && response.body() != null) {
                    val sensorData = response.body()!!
                    
                    Log.d(TAG, "📦 JSON recibido - isAvailable: ${sensorData.isAvailable}, distance: ${sensorData.distance}cm")
                    
                    // Crear o actualizar ParkingSpace
                    val parkingSpace = if (previousState != null && previousState!!.id == sensorData.spaceId) {
                        // Actualizar espacio existente
                        previousState!!.copy(
                            isAvailable = sensorData.isAvailable,
                            distance = sensorData.distance.toInt()
                        ).also { updated ->
                            // Detectar cambio de estado LIBRE → OCUPADO
                            if (previousState!!.isAvailable && !sensorData.isAvailable) {
                                updated.occupiedSince = System.currentTimeMillis()
                                Log.d(TAG, "🚗 Espacio ocupado - iniciando contador")
                            }
                            // Detectar cambio de estado OCUPADO → LIBRE
                            else if (!previousState!!.isAvailable && sensorData.isAvailable) {
                                updated.occupiedSince = null
                                updated.occupiedTime = 0
                                Log.d(TAG, "✅ Espacio liberado - reseteando contador")
                            }
                            // Mantener timestamp si sigue ocupado
                            else if (!sensorData.isAvailable) {
                                updated.occupiedSince = previousState!!.occupiedSince
                            }
                        }
                    } else {
                        // Crear nuevo espacio
                        ParkingSpace(
                            id = sensorData.spaceId,
                            isAvailable = sensorData.isAvailable,
                            occupiedTime = 0,
                            distance = sensorData.distance.toInt(),
                            occupiedSince = if (!sensorData.isAvailable) System.currentTimeMillis() else null
                        )
                    }
                    
                    previousState = parkingSpace
                    
                    Log.d(TAG, "✅ Datos procesados: ${sensorData.spaceId} - " +
                            "${if (sensorData.isAvailable) "LIBRE" else "OCUPADO"} - " +
                            "${sensorData.distance}cm" +
                            if (!sensorData.isAvailable) " - ${parkingSpace.getFormattedOccupiedTime()}" else "")
                    
                    emit(Result.success(parkingSpace))
                } else {
                    val error = "Error HTTP: ${response.code()}"
                    Log.e(TAG, "❌ $error")
                    emit(Result.failure(IOException(error)))
                }
                
            } catch (e: IOException) {
                Log.e(TAG, "❌ Error de conexión: ${e.message}")
                emit(Result.failure(e))
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error inesperado: ${e.message}")
                e.printStackTrace()
                emit(Result.failure(e))
            }
            
            // Esperar 2 segundos antes de la siguiente consulta
            delay(2000)
        }
    }
    
    /**
     * Obtiene el estado una sola vez (sin polling)
     */
    suspend fun getParkingSpaceStatusOnce(): Result<ParkingSpace> {
        return try {
            val response = apiService.getParkingStatus()
            
            if (response.isSuccessful && response.body() != null) {
                val sensorData = response.body()!!
                val parkingSpace = ParkingSpace(
                    id = sensorData.spaceId,
                    isAvailable = sensorData.isAvailable,
                    occupiedTime = 0,
                    distance = sensorData.distance.toInt(),
                    occupiedSince = if (!sensorData.isAvailable) System.currentTimeMillis() else null
                )
                Result.success(parkingSpace)
            } else {
                Result.failure(IOException("Error HTTP: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Actualiza la IP del ESP32
     */
    fun updateEsp32Ip(ip: String) {
        RetrofitClient.updateBaseUrl(ip)
        // Resetear estado anterior al cambiar IP
        previousState = null
        Log.d(TAG, "📍 IP actualizada: ${RetrofitClient.getBaseUrl()}")
    }
    
    /**
     * Obtiene la IP configurada actualmente
     */
    fun getCurrentIp(): String {
        return RetrofitClient.getBaseUrl()
            .replace("http://", "")
            .replace("/", "")
    }
}
