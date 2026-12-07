package seriouschoi.aircheck.config

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import seriouschoi.aircheck.core.config.ApiConfig
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ApiConfigModule {

    @Binds
    @Singleton
    abstract fun bindApiConfig(impl: ProdApiConfig): ApiConfig
}
