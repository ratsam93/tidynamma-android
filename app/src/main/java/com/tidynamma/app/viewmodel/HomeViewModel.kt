package com.tidynamma.app.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.tidynamma.app.data.model.Ward
import com.tidynamma.app.data.repository.TicketRepository
import com.tidynamma.app.data.repository.WardRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wardRepository: WardRepository,
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _currentWard = MutableStateFlow<Ward?>(null)
    val currentWard: StateFlow<Ward?> = _currentWard.asStateFlow()

    val openTicketCount = ticketRepository.getOpenTicketCount()
    val inProgressTicketCount = ticketRepository.getInProgressTicketCount()

    @SuppressLint("MissingPermission")
    fun fetchCurrentWard() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location: Location? ->
                val loc = location ?: return@addOnSuccessListener
                viewModelScope.launch {
                    _currentWard.value = wardRepository.findWardByLocation(loc.latitude, loc.longitude)
                }
            }
            .addOnFailureListener {
                // Fallback to Koramangala (ward 1) for mockup
                _currentWard.value = wardRepository.wards.first()
            }
    }

    /** Use default ward (Koramangala) if permissions denied */
    fun useFallbackWard() {
        _currentWard.value = wardRepository.wards.first()
    }
}
