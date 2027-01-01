package seriouschoi.aircheck.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

/**
 * 지금 시각을 주는 [Clock] (#306).
 *
 * 시각을 직접 읽지 않고 주입받아야 테스트에서 시간을 옮길 수 있다.
 * 시각의 차이만 재므로 시간대가 필요 없어 UTC로 둔다
 */
@Module
@InstallIn(SingletonComponent::class)
object ClockModule {

    @Provides
    fun provideClock(): Clock = Clock.systemUTC()
}
