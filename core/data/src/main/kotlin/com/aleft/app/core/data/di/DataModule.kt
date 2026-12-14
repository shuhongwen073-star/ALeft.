package com.aleft.app.core.data.di

import android.content.Context
import android.os.SystemClock
import androidx.room.Room
import com.aleft.app.core.common.flight.FlightEngine
import com.aleft.app.core.common.flight.FlightSessionStore
import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.BoardingPassDao
import com.aleft.app.core.data.dao.DataMetaDao
import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.dao.FlightSessionDao
import com.aleft.app.core.data.dao.InterruptionDao
import com.aleft.app.core.data.db.ALeftDatabase
import com.aleft.app.core.data.repository.AirportRepository
import com.aleft.app.core.data.repository.AirportRepositoryImpl
import com.aleft.app.core.data.repository.BoardingPassRepository
import com.aleft.app.core.data.repository.BoardingPassRepositoryImpl
import com.aleft.app.core.data.repository.CatalogRepository
import com.aleft.app.core.data.repository.FakeCatalogRepository
import com.aleft.app.core.data.repository.FlightRepository
import com.aleft.app.core.data.repository.FlightRepositoryImpl
import com.aleft.app.core.data.repository.RoomFlightSessionStore
import com.aleft.app.core.data.repository.StatisticsRepository
import com.aleft.app.core.data.repository.StatisticsRepositoryImpl
import com.aleft.app.core.data.repository.CollectionRepository
import com.aleft.app.core.data.repository.CollectionRepositoryImpl
import com.aleft.app.core.data.repository.AchievementRepository
import com.aleft.app.core.data.repository.AchievementRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ALeftDatabase =
        Room.databaseBuilder(context, ALeftDatabase::class.java, "aleft.db").build()

    @Provides
    fun provideFlightRecordDao(db: ALeftDatabase): FlightRecordDao = db.flightRecordDao()

    @Provides
    @Singleton
    fun provideFlightRepository(dao: FlightRecordDao): FlightRepository =
        FlightRepositoryImpl(dao)

    @Provides
    fun provideAirportDao(db: ALeftDatabase): AirportDao = db.airportDao()

    @Provides
    fun provideDataMetaDao(db: ALeftDatabase): DataMetaDao = db.dataMetaDao()

    @Provides
    @Singleton
    fun provideAirportRepository(
        airportDao: AirportDao,
        dataMetaDao: DataMetaDao,
    ): AirportRepository = AirportRepositoryImpl(airportDao, dataMetaDao)

    @Provides
    fun provideBoardingPassDao(db: ALeftDatabase): BoardingPassDao = db.boardingPassDao()

    @Provides
    @Singleton
    fun provideBoardingPassRepository(dao: BoardingPassDao): BoardingPassRepository =
        BoardingPassRepositoryImpl(dao)

    @Provides
    fun provideFlightSessionDao(db: ALeftDatabase): FlightSessionDao = db.flightSessionDao()

    @Provides
    fun provideInterruptionDao(db: ALeftDatabase): InterruptionDao = db.interruptionDao()

    @Provides
    @Singleton
    fun provideFlightSessionStore(dao: FlightSessionDao): FlightSessionStore =
        RoomFlightSessionStore(dao)

    @Provides
    @Singleton
    fun provideFlightEngine(store: FlightSessionStore): FlightEngine =
        FlightEngine(store, monotonicMillis = { SystemClock.elapsedRealtime() })

    @Provides
    @Singleton
    fun provideStatisticsRepository(dao: FlightRecordDao): StatisticsRepository =
        StatisticsRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideCollectionRepository(
        flightDao: FlightRecordDao,
        airportDao: AirportDao,
    ): CollectionRepository = CollectionRepositoryImpl(flightDao, airportDao)

    @Provides
    @Singleton
    fun provideAchievementRepository(
        flightDao: FlightRecordDao,
        airportDao: AirportDao,
    ): AchievementRepository = AchievementRepositoryImpl(flightDao, airportDao)

    @Provides
    @Singleton
    fun provideCatalogRepository(): CatalogRepository = FakeCatalogRepository()
}
