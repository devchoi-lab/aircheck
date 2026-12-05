package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherForecast

/** 섹션 하나의 로딩 상태. 예보와 공기질은 별개 API라서 섹션마다 따로 갖는다. */
internal sealed interface SectionState<out T> {
    data object Loading : SectionState<Nothing>

    data object Failure : SectionState<Nothing>

    data class Success<T>(val data: T) : SectionState<T>
}

/** 한 지역 페이지의 상태 */
internal data class WeatherPageState(
    /** 현재 날씨, 시간별, 일별은 한 번의 예보 조회에서 같이 온다 */
    val forecast: SectionState<WeatherForecast> = SectionState.Loading,
    val air: SectionState<AirQualityInfo> = SectionState.Loading,
)
