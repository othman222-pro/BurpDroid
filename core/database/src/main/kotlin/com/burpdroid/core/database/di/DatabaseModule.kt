package com.burpdroid.core.database.di

import android.content.Context
import androidx.room.Room
import com.burpdroid.core.database.BurpDatabase
import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.database.dao.ScopeDao
import com.burpdroid.core.database.dao.SessionDao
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
    fun provideDatabase(@ApplicationContext context: Context): BurpDatabase =
        Room.databaseBuilder(context, BurpDatabase::class.java, "burpdroid.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHistoryDao(db: BurpDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideSessionDao(db: BurpDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideScopeDao(db: BurpDatabase): ScopeDao = db.scopeDao()
}
