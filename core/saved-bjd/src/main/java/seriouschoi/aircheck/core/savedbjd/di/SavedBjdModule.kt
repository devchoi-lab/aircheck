package seriouschoi.aircheck.core.savedbjd.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import seriouschoi.aircheck.core.savedbjd.SavedBjdRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SavedBjdModule {

    @Binds
    @Singleton
    abstract fun bindSavedBjdRepository(impl: SavedBjdRepositoryImpl): SavedBjdRepository
}
