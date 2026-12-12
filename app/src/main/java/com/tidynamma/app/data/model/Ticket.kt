package com.tidynamma.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A debris report ticket raised by a citizen.
 * Stored locally in Room DB.
 */
@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** Human-readable ticket number e.g. BLR-2026-0042 */
    val ticketNumber: String = "",

    val photoPath: String,
    val latitude: Double,
    val longitude: Double,
    val wardId: Int,
    val wardName: String,
    val vendorId: Int,
    val vendorName: String,
    val vendorPhone: String,

    val debrisType: DebrisType,
    val description: String = "",

    val status: TicketStatus = TicketStatus.OPEN,
    val createdAt: Long = System.currentTimeMillis()
)

enum class DebrisType(val displayName: String, val emoji: String) {
    CONSTRUCTION("Construction Waste", "🧱"),
    GARBAGE("Garbage Dump", "🗑️"),
    ROAD_BLOCKAGE("Road Blockage", "🚧"),
    WATERWAY("Waterway Debris", "💧"),
    OTHER("Other", "📌")
}

enum class TicketStatus(val displayName: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}
