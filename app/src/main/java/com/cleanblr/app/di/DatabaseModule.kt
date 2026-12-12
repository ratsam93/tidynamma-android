package com.cleanblr.app.di

import android.content.Context
import androidx.room.Room
import com.cleanblr.app.data.local.CleanBLRDatabase
import com.cleanblr.app.data.local.TicketDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CleanBLRDatabase {
        return Room.databaseBuilder(
            context,
            CleanBLRDatabase::class.java,
            CleanBLRDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideTicketDao(database: CleanBLRDatabase): TicketDao {
        return database.ticketDao()
    }
}
