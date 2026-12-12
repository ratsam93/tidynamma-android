package com.cleanblr.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cleanblr.app.data.model.Ticket

@Database(
    entities = [Ticket::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CleanBLRDatabase : RoomDatabase() {
    abstract fun ticketDao(): TicketDao

    companion object {
        const val DATABASE_NAME = "cleanblr_db"
    }
}
