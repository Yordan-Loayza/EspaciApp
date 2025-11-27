package com.example.espaciapp.data.model

/**
 * Modelo de datos para un espacio de estacionamiento
 *
 * @param id Identificador del espacio (ej: "A-1", "B-5")
 * @param isAvailable true si el espacio está libre, false si está ocupado
 * @param occupiedTime Tiempo en minutos que el espacio ha estado ocupado (0 si está libre)
 * @param distance Distancia medida por el sensor en cm (para integración futura con Arduino)
 */
data class ParkingSpace(
    val id: String,
    var isAvailable: Boolean,
    var occupiedTime: Int = 0,
    var distance: Int = 0
)