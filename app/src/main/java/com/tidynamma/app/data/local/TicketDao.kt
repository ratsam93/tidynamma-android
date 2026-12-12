package com.tidynamma.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tidynamma.app.data.model.Ticket
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: Ticket): Long

    @Query("SELECT * FROM tickets ORDER BY createdAt DESC")
    fun getAllTickets(): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE id = :ticketId")
    suspend fun getTicketById(ticketId: Long): Ticket?

    @Query("SELECT COUNT(*) FROM tickets WHERE status = 'OPEN'")
    fun getOpenTicketCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tickets WHERE status = 'IN_PROGRESS'")
    fun getInProgressTicketCount(): Flow<Int>
}
