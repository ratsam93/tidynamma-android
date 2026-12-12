package com.tidynamma.app.di

import android.content.Context
import androidx.room.Room
import com.tidynamma.app.data.local.TidyNammaDatabase
import com.tidynamma.app.data.local.TicketDao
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
    fun provideDatabase(@ApplicationContext context: Context): TidyNammaDatabase {
        return Room.databaseBuilder(
            context,
            TidyNammaDatabase::class.java,
            TidyNammaDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideTicketDao(database: TidyNammaDatabase): TicketDao {
        return database.ticketDao()
    }
}
