package seriouschoi.aircheck.core.location.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import seriouschoi.aircheck.core.location.CurrentLocationRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindCurrentLocationRepository(
        impl: CurrentLocationRepositoryImpl,
    ): CurrentLocationRepository
}
