package com.tidynamma.app.data.model

/**
 * A debris cleanup vendor assigned to a specific ward.
 */
data class Vendor(
    val id: Int,
    val wardId: Int,
    val name: String,
    val phone: String,
    val category: VendorCategory,
    val rating: Float = 4.0f
)

enum class VendorCategory(val displayName: String) {
    CONSTRUCTION("Construction Waste"),
    GARBAGE("Garbage & Waste"),
    WATERWAY("Waterway Clearance"),
    ROAD("Road Debris"),
    GENERAL("General Cleanup")
}
