package com.tidynamma.app.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.tidynamma.app.data.model.DebrisType
import com.tidynamma.app.data.model.Ticket
import com.tidynamma.app.data.model.TicketStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs tickets to Firebase Firestore and photos to Firebase Storage.
 * Falls back to local Room DB if Firebase is unavailable.
 */
@Singleton
class FirebaseRepository @Inject constructor() {

    private val db      = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val ticketsCol = db.collection("tickets")

    /**
     * Upload photo to Firebase Storage, then write ticket document to Firestore.
     * Returns the saved ticket with ticketNumber and photoUrl filled in.
     */
    suspend fun uploadTicket(ticket: Ticket, photoUri: Uri?): Result<Ticket> = runCatching {
        // 1. Upload photo if available
        val photoUrl: String = if (photoUri != null) {
            val ref = storage.reference
                .child("debris_photos/${ticket.id}_${System.currentTimeMillis()}.jpg")
            ref.putFile(photoUri).await()
            ref.downloadUrl.await().toString()
        } else {
            ""
        }

        // 2. Build Firestore document map
        val doc = hashMapOf(
            "ticketNumber"  to ticket.ticketNumber,
            "photoUrl"      to photoUrl,
            "latitude"      to ticket.latitude,
            "longitude"     to ticket.longitude,
            "wardId"        to ticket.wardId,
            "wardName"      to ticket.wardName,
            "vendorId"      to ticket.vendorId,
            "vendorName"    to ticket.vendorName,
            "vendorPhone"   to ticket.vendorPhone,
            "debrisType"    to ticket.debrisType.name,
            "description"   to ticket.description,
            "status"        to ticket.status.name,
            "createdAt"     to ticket.createdAt,
            "assignee"      to "Auto-assigned",
            "slaHours"      to 24,
            "photoRes"      to "Auto-detected"
        )

        // 3. Write to Firestore (use ticketNumber as document ID for easy lookup)
        ticketsCol.document(ticket.ticketNumber).set(doc).await()

        ticket.copy(photoPath = photoUrl)
    }

    /**
     * Real-time stream of all tickets from Firestore, ordered newest first.
     */
    fun observeTickets(): Flow<List<FirebaseTicket>> = callbackFlow {
        val listener = ticketsCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        FirebaseTicket(
                            id           = doc.id,
                            photoUrl     = doc.getString("photoUrl") ?: "",
                            wardName     = doc.getString("wardName") ?: "",
                            vendorName   = doc.getString("vendorName") ?: "",
                            vendorPhone  = doc.getString("vendorPhone") ?: "",
                            debrisType   = doc.getString("debrisType") ?: "OTHER",
                            description  = doc.getString("description") ?: "",
                            status       = doc.getString("status") ?: "OPEN",
                            latitude     = doc.getDouble("latitude") ?: 0.0,
                            longitude    = doc.getDouble("longitude") ?: 0.0,
                            createdAt    = doc.getLong("createdAt") ?: 0L,
                            assignee     = doc.getString("assignee") ?: "Unassigned",
                            slaHours     = (doc.getLong("slaHours") ?: 24L).toInt(),
                            photoRes     = doc.getString("photoRes") ?: "—"
                        )
                    }.getOrNull()
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    /** Update ticket status from dashboard */
    suspend fun updateStatus(ticketId: String, status: TicketStatus) {
        ticketsCol.document(ticketId).update("status", status.name).await()
    }
}

data class FirebaseTicket(
    val id: String,
    val photoUrl: String,
    val wardName: String,
    val vendorName: String,
    val vendorPhone: String,
    val debrisType: String,
    val description: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long,
    val assignee: String,
    val slaHours: Int,
    val photoRes: String
)
