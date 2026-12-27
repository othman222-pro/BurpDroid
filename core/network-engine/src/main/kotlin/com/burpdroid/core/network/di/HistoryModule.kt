package com.burpdroid.core.network.di

import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.network.history.RoomHistorySink
import com.burpdroid.core.network.proxy.HistorySink
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HistoryModule {

    @Provides
    @Singleton
    fun provideHistorySink(historyDao: HistoryDao): HistorySink =
        RoomHistorySink(historyDao)
}
