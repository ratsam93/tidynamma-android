package com.tidynamma.app.data.repository

import android.content.Context
import com.tidynamma.app.data.model.Vendor
import com.tidynamma.app.data.model.VendorCategory
import com.tidynamma.app.data.model.Ward
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/** Loads and queries ward + vendor data from the bundled mock_data.json asset. */
@Singleton
class WardRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private data class MockData(
        val wards: List<WardJson>,
        val vendors: List<VendorJson>
    )

    private data class WardJson(
        val id: Int,
        val name: String,
        val number: Int,
        val zone: String,
        val centerLat: Double,
        val centerLng: Double,
        val radiusKm: Double
    )

    private data class VendorJson(
        val id: Int,
        val wardId: Int,
        val name: String,
        val phone: String,
        val category: String,
        val rating: Float
    )

    private val mockData: MockData by lazy {
        val json = context.assets.open("mock_data.json").bufferedReader().readText()
        Gson().fromJson(json, MockData::class.java)
    }

    val wards: List<Ward> by lazy {
        mockData.wards.map {
            Ward(it.id, it.name, it.number, it.zone, it.centerLat, it.centerLng, it.radiusKm)
        }
    }

    val vendors: List<Vendor> by lazy {
        mockData.vendors.map {
            Vendor(
                id = it.id,
                wardId = it.wardId,
                name = it.name,
                phone = it.phone,
                category = runCatching { VendorCategory.valueOf(it.category) }
                    .getOrDefault(VendorCategory.GENERAL),
                rating = it.rating
            )
        }
    }

    /** Find the nearest ward to the given coordinates using Haversine distance. */
    fun findWardByLocation(lat: Double, lng: Double): Ward {
        return wards.minByOrNull { ward ->
            haversineKm(lat, lng, ward.centerLat, ward.centerLng)
        } ?: wards.first()
    }

    /** Get all vendors for a given ward id. */
    fun getVendorsForWard(wardId: Int): List<Vendor> {
        return vendors.filter { it.wardId == wardId }
    }

    /** Get the primary vendor for a ward (first one). */
    fun getPrimaryVendor(wardId: Int): Vendor? {
        return vendors.firstOrNull { it.wardId == wardId }
    }

    // Haversine formula — returns distance in km
    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
