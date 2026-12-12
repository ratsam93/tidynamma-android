package com.tidynamma.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tidynamma.app.data.model.Ticket

@Database(
    entities = [Ticket::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TidyNammaDatabase : RoomDatabase() {
    abstract fun ticketDao(): TicketDao

    companion object {
        const val DATABASE_NAME = "TidyNamma_db"
    }
}
