package com.tidynamma.app.data.repository

import com.tidynamma.app.data.local.TicketDao
import com.tidynamma.app.data.model.Ticket
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TicketRepository @Inject constructor(
    private val ticketDao: TicketDao
) {
    fun getAllTickets(): Flow<List<Ticket>> = ticketDao.getAllTickets()

    fun getOpenTicketCount(): Flow<Int> = ticketDao.getOpenTicketCount()

    fun getInProgressTicketCount(): Flow<Int> = ticketDao.getInProgressTicketCount()

    suspend fun saveTicket(ticket: Ticket): Ticket {
        val id = ticketDao.insertTicket(ticket)
        val ticketNumber = generateTicketNumber(id)
        val withNumber = ticket.copy(id = id, ticketNumber = ticketNumber)
        ticketDao.insertTicket(withNumber)
        return withNumber
    }

    private fun generateTicketNumber(id: Long): String {
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        return "BLR-$year-${id.toString().padStart(4, '0')}"
    }
}
