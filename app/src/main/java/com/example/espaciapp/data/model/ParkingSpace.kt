package com.example.espaciapp.data.model

/**
 * Modelo de datos para un espacio de estacionamiento
 *
 * @param id Identificador del espacio (ej: "A-1", "B-5")
 * @param isAvailable true si el espacio está libre, false si está ocupado
 * @param occupiedTime Tiempo en segundos que el espacio ha estado ocupado (0 si está libre)
 * @param distance Distancia medida por el sensor en cm
 * @param occupiedSince Timestamp (millis) de cuando se ocupó el espacio, null si está libre
 */
data class ParkingSpace(
    val id: String,
    var isAvailable: Boolean,
    var occupiedTime: Int = 0,  // Tiempo en segundos
    var distance: Int = 0,
    var occupiedSince: Long? = null  // Timestamp cuando se ocupó
) {
    /**
     * Calcula el tiempo transcurrido desde que se ocupó
     * @return Tiempo en segundos, 0 si está libre
     */
    fun getOccupiedDuration(): Int {
        return if (!isAvailable && occupiedSince != null) {
            ((System.currentTimeMillis() - occupiedSince!!) / 1000).toInt()
        } else {
            0
        }
    }
    
    /**
     * Formatea el tiempo de ocupación como "Xm Ys"
     */
    fun getFormattedOccupiedTime(): String {
        val duration = getOccupiedDuration()
        if (duration == 0) return ""
        
        val minutes = duration / 60
        val seconds = duration % 60
        
        return when {
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }
}