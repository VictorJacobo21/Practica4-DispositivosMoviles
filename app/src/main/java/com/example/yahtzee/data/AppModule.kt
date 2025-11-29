package com.example.yahtzee.data

import android.content.Context
import com.example.yahtzee.data.AppDatabase
import com.example.yahtzee.data.GameResultDao
import com.example.yahtzee.data.ScoresRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase =
        AppDatabase.getDatabase(appContext)

    @Provides
    fun provideGameResultDao(db: AppDatabase): GameResultDao = db.gameResultDao()

    @Provides
    @Singleton
    fun provideScoresRepository(dao: GameResultDao): ScoresRepository =
        ScoresRepository(dao)
}
