package com.tidynamma.app.data.model

/**
 * Represents a Bengaluru ward / constituency.
 */
data class Ward(
    val id: Int,
    val name: String,
    val number: Int,
    val zone: String,          // e.g. "East", "West", "South", "North", "Central"
    val centerLat: Double,
    val centerLng: Double,
    val radiusKm: Double = 1.5 // approximate radius for mock geofence detection
)
