package seriouschoi.aircheck.core.weatherapi.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import seriouschoi.aircheck.core.domain.repository.AirMeasurementRepository
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
import seriouschoi.aircheck.core.domain.repository.WeatherSummaryRepository
import seriouschoi.aircheck.core.weatherapi.AirMeasurementRepositoryImpl
import seriouschoi.aircheck.core.weatherapi.ForecastRepositoryImpl
import seriouschoi.aircheck.core.weatherapi.WeatherApi
import seriouschoi.aircheck.core.weatherapi.WeatherSummaryRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WeatherApiModule {

    @Binds
    @Singleton
    abstract fun bindWeatherSummaryRepository(impl: WeatherSummaryRepositoryImpl): WeatherSummaryRepository

    @Binds
    @Singleton
    abstract fun bindForecastRepository(impl: ForecastRepositoryImpl): ForecastRepository

    @Binds
    @Singleton
    abstract fun bindAirMeasurementRepository(impl: AirMeasurementRepositoryImpl): AirMeasurementRepository

    companion object {
        /** Retrofit은 :core:network NetworkModule이 제공 */
        @Provides
        @Singleton
        fun provideWeatherApi(retrofit: Retrofit): WeatherApi = retrofit.create(WeatherApi::class.java)
    }
}
