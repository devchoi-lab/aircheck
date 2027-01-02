package seriouschoi.aircheck.feature.weather.ui.v2.bjdweather

import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.summary.RELOAD_AFTER

/** 법정동 날씨 화면에서 일어나는 동작 */
internal sealed interface BjdWeatherIntent {
    /**
     * 이 동의 날씨를 보여 주기. 화면이 보일 때 보낸다.
     * 같은 동을 받은 지 [RELOAD_AFTER]가 안 됐으면 다시 받지 않는다 (#306)
     *
     * @param dongName 맨 위 줄에 쓸 이름
     */
    data class Show(val location: LatLng, val dongName: String) : BjdWeatherIntent

    /** 당겨서 새로고침, 오류 뒤 다시 시도. 받은 지 얼마 안 됐어도 다시 받는다 (#306) */
    data object Refresh : BjdWeatherIntent
}
