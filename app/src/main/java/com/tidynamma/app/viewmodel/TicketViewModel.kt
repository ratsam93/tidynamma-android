package com.tidynamma.app.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tidynamma.app.data.model.DebrisType
import com.tidynamma.app.data.model.Ticket
import com.tidynamma.app.data.model.Vendor
import com.tidynamma.app.data.model.Ward
import com.tidynamma.app.data.repository.FirebaseRepository
import com.tidynamma.app.data.repository.TicketRepository
import com.tidynamma.app.data.repository.WardRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TicketDraft(
    val photoUri: Uri? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val ward: Ward? = null,
    val vendor: Vendor? = null,
    val debrisType: DebrisType = DebrisType.CONSTRUCTION,
    val description: String = ""
)

@HiltViewModel
class TicketViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wardRepository: WardRepository,
    private val ticketRepository: TicketRepository,
    private val firebaseRepository: FirebaseRepository
) : ViewModel() {

    private val _uploadStatus = MutableStateFlow<String?>(null)
    val uploadStatus: StateFlow<String?> = _uploadStatus.asStateFlow()

    private val _draft = MutableStateFlow(TicketDraft())
    val draft: StateFlow<TicketDraft> = _draft.asStateFlow()

    private val _locationStatus = MutableStateFlow("Detecting location…")
    val locationStatus: StateFlow<String> = _locationStatus.asStateFlow()

    private val _submittedTicket = MutableStateFlow<Ticket?>(null)
    val submittedTicket: StateFlow<Ticket?> = _submittedTicket.asStateFlow()

    fun setPhoto(uri: Uri) {
        _draft.value = _draft.value.copy(photoUri = uri)
    }

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        _locationStatus.value = "Detecting location…"
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    updateWardFromLocation(location.latitude, location.longitude)
                } else {
                    useFallbackLocation()
                }
            }
            .addOnFailureListener { useFallbackLocation() }
    }

    private fun updateWardFromLocation(lat: Double, lng: Double) {
        viewModelScope.launch {
            val ward = wardRepository.findWardByLocation(lat, lng)
            val vendor = wardRepository.getPrimaryVendor(ward.id)
            _draft.value = _draft.value.copy(
                latitude = lat,
                longitude = lng,
                ward = ward,
                vendor = vendor
            )
            _locationStatus.value = "${ward.name}, Ward #${ward.number}"
        }
    }

    fun useFallbackLocation() {
        val ward = wardRepository.wards.first()
        val vendor = wardRepository.getPrimaryVendor(ward.id)
        _draft.value = _draft.value.copy(
            latitude = ward.centerLat,
            longitude = ward.centerLng,
            ward = ward,
            vendor = vendor
        )
        _locationStatus.value = "${ward.name}, Ward #${ward.number}"
    }

    fun updateDebrisType(type: DebrisType) {
        _draft.value = _draft.value.copy(debrisType = type)
    }

    fun updateDescription(desc: String) {
        _draft.value = _draft.value.copy(description = desc)
    }

    fun submitTicket() {
        val d = _draft.value
        val ward = d.ward ?: return
        val vendor = d.vendor ?: return
        viewModelScope.launch {
            _uploadStatus.value = "Saving locally…"
            val ticket = Ticket(
                photoPath = d.photoUri?.toString() ?: "",
                latitude = d.latitude,
                longitude = d.longitude,
                wardId = ward.id,
                wardName = "${ward.name}, Ward #${ward.number}",
                vendorId = vendor.id,
                vendorName = vendor.name,
                vendorPhone = vendor.phone,
                debrisType = d.debrisType,
                description = d.description
            )
            // 1. Save locally to Room DB
            val saved = ticketRepository.saveTicket(ticket)
            _submittedTicket.value = saved

            // 2. Upload to Firebase (non-blocking — fires in background)
            _uploadStatus.value = "Syncing to cloud ☁️…"
            firebaseRepository.uploadTicket(saved, d.photoUri)
                .onSuccess { _uploadStatus.value = "✅ Synced to dashboard!" }
                .onFailure { _uploadStatus.value = "⚠️ Saved locally (cloud sync failed)" }
        }
    }

    fun resetDraft() {
        _draft.value = TicketDraft()
        _submittedTicket.value = null
        _uploadStatus.value = null
        _locationStatus.value = "Detecting location…"
    }
}
