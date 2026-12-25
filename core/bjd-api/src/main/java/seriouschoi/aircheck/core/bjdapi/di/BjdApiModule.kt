package seriouschoi.aircheck.core.bjdapi.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import seriouschoi.aircheck.core.bjdapi.BjdApi
import seriouschoi.aircheck.core.bjdapi.BjdRepositoryImpl
import seriouschoi.aircheck.core.domain.repository.BjdRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BjdApiModule {

    @Binds
    @Singleton
    abstract fun bindBjdRepository(impl: BjdRepositoryImpl): BjdRepository

    companion object {
        /** Retrofit은 :core:network NetworkModule이 제공 */
        @Provides
        @Singleton
        fun provideBjdApi(retrofit: Retrofit): BjdApi = retrofit.create(BjdApi::class.java)
    }
}
