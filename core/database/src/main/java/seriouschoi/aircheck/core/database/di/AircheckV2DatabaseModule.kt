package seriouschoi.aircheck.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import seriouschoi.aircheck.core.database.AircheckV2Database
import seriouschoi.aircheck.core.database.SavedBjdDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AircheckV2DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AircheckV2Database =
        Room.databaseBuilder(context, AircheckV2Database::class.java, AircheckV2Database.DB_NAME)
            .build()

    @Provides
    fun provideSavedBjdDao(db: AircheckV2Database): SavedBjdDao = db.savedBjdDao()
}
