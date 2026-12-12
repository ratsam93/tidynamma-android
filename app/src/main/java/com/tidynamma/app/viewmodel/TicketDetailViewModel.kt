package com.tidynamma.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.tidynamma.app.data.local.TicketDao
import com.tidynamma.app.data.model.Ticket
import com.tidynamma.app.data.model.TicketStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TicketDetailViewModel @Inject constructor(
    private val ticketDao: TicketDao
) : ViewModel() {

    private val _ticket = MutableStateFlow<Ticket?>(null)
    val ticket: StateFlow<Ticket?> = _ticket.asStateFlow()

    // "OPEN" / "IN_PROGRESS" / "RESOLVED" — updated live from Firestore
    private val _liveStatus = MutableStateFlow<String?>(null)
    val liveStatus: StateFlow<String?> = _liveStatus.asStateFlow()

    private val _statusUpdatedAt = MutableStateFlow<Long?>(null)
    val statusUpdatedAt: StateFlow<Long?> = _statusUpdatedAt.asStateFlow()

    private var firestoreListener: com.google.firebase.firestore.ListenerRegistration? = null

    /** Load ticket from local Room DB then subscribe to Firestore for live status changes */
    fun loadTicket(id: Long) {
        viewModelScope.launch {
            val t = ticketDao.getTicketById(id)
            _ticket.value = t
            // Start Firestore real-time listener using ticketNumber as document ID
            if (t != null && t.ticketNumber.isNotBlank()) {
                subscribeToFirestore(t.ticketNumber)
            }
        }
    }

    /** Listen to Firestore document for this ticket — updates status in real-time */
    private fun subscribeToFirestore(ticketNumber: String) {
        firestoreListener?.remove()
        firestoreListener = FirebaseFirestore.getInstance()
            .collection("tickets")
            .document(ticketNumber)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                val remoteStatus = snapshot.getString("status") ?: return@addSnapshotListener
                // Only update if status actually changed
                if (remoteStatus != _liveStatus.value) {
                    _liveStatus.value = remoteStatus
                    _statusUpdatedAt.value = System.currentTimeMillis()
                    // Also update local Room DB to persist the change
                    viewModelScope.launch {
                        _ticket.value?.let { t ->
                            val updated = t.copy(
                                status = runCatching { TicketStatus.valueOf(remoteStatus) }
                                    .getOrDefault(t.status)
                            )
                            ticketDao.insertTicket(updated)   // REPLACE strategy updates in-place
                            _ticket.value = updated
                        }
                    }
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        firestoreListener?.remove()
    }
}
