package seriouschoi.aircheck.feature.weather.ui.v2.bjdweather

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryIntent
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryView

/**
 * 고른 법정동 한 곳의 날씨 화면 (#310). 위치가 고정이라, 당기거나 다시 시도하면 날씨만 다시 받는다.
 *
 * 페이저의 저장한 동 페이지, 동 미리보기, 저장한 동 미리보기가 쓴다.
 * 화면이 보이거나 동이 바뀔 때 [BjdWeatherIntent.Show]를 보낸다.
 *
 * @param dongName 맨 위 줄에 쓸 이름
 * @param actions 맨 위 줄 오른쪽 버튼. [WeatherSummaryView] 참고
 * @param indicator 맨 위 줄 아래 페이저 인디케이터. [WeatherSummaryView] 참고
 * @param viewModelKey 한 화면(내비게이션 항목)에 이 화면을 여러 개 그릴 때 주는 키 (#270).
 *   페이저처럼 여러 개를 그리면서 키가 같으면 ViewModel 하나를 같이 써서, 마지막에 보낸 동으로 덮인다.
 *   ViewModel은 키별로 내비게이션 항목이 없어질 때까지 남는다
 */
@Composable
internal fun BjdWeatherScreen(
    location: LatLng,
    dongName: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    indicator: @Composable () -> Unit = {},
    viewModelKey: String? = null,
    viewModel: BjdWeatherViewModel = hiltViewModel(key = viewModelKey),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, location, dongName) {
        viewModel.onIntent(BjdWeatherIntent.Show(location, dongName))
    }

    WeatherSummaryView(
        state = state,
        onIntent = { intent -> viewModel.onIntent(intent.toBjdWeatherIntent()) },
        modifier = modifier,
        actions = actions,
        indicator = indicator,
    )
}

/**
 * 요약 화면의 동작을 법정동의 동작으로 바꾼다. 당기기와 다시 시도 모두 날씨만 다시 받는다.
 *
 * 타입마다 적는다. 요약 화면에 동작이 늘면 여기서 컴파일이 막혀, 어디로 보낼지 정하게 된다
 */
private fun WeatherSummaryIntent.toBjdWeatherIntent(): BjdWeatherIntent = when (this) {
    WeatherSummaryIntent.Refresh -> BjdWeatherIntent.Refresh
    WeatherSummaryIntent.Retry -> BjdWeatherIntent.Refresh
}
