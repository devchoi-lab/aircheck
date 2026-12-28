package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.feature.weather.ui.v2.common.toConditionState
import seriouschoi.aircheck.feature.weather.ui.v2.common.toRoundedTemperatureText
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjd.SavedBjdListUiState.Mode
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjd.SavedBjdListUiState.Status

/* 관리 화면 상태 변화. ViewModel은 언제 바꿀지만 정하고, 어떻게 바뀌는지는 여기서 정한다 */

/**
 * 목록 관찰 시작.
 * 이미 목록을 보여 주고 있으면 그대로 둔다. 순서 저장에 실패해 다시 읽을 때 목록이 깜빡이거나
 * 스크롤이 맨 위로 가지 않게 한다. DB 목록이 오면 저장된 순서로 바뀐다 (#236)
 */
internal fun SavedBjdListUiState.loading(): SavedBjdListUiState =
    if (status == Status.LOADED) this else copy(status = Status.LOADING)

/** 목록을 읽지 못함 */
internal fun SavedBjdListUiState.failed(): SavedBjdListUiState = copy(status = Status.FAILED)

/**
 * 새 목록 반영. 다 지우면 편집할 게 없으니 보기 모드로 돌아간다
 *
 * 이미 받은 날씨는 코드로 찾아 남긴다. 지우거나 순서를 바꿀 때마다 날씨가 사라졌다 나오지 않게 (#243)
 */
internal fun SavedBjdListUiState.withSaved(list: List<SavedBjd>): SavedBjdListUiState {
    val weathers: Map<String, SavedBjdWeather?> = this.items.associate { it.code to it.weather }
    val items: List<SavedBjdItem> = list.map { it.toItem(weather = weathers[it.code]) }
    return copy(
        items = items,
        status = Status.LOADED,
        mode = if (items.isEmpty()) Mode.VIEWING else mode,
    )
}

/**
 * 드래그 중 [fromCode]인 동을 [toCode]인 동 자리로 옮긴다 (#236)
 *
 * 드래그 중에 DB가 새 목록을 보내 동이 사라졌으면 둘 중 하나가 없을 수 있다. 그때는 그대로 둔다.
 * 다음 Move나 DB 목록이 화면을 맞춘다
 */
internal fun SavedBjdListUiState.moved(fromCode: String, toCode: String): SavedBjdListUiState {
    val from: Int = items.indexOfFirst { it.code == fromCode }
    val to: Int = items.indexOfFirst { it.code == toCode }
    if (from < 0 || to < 0) return this
    val moved: List<SavedBjdItem> = items.toMutableList().apply { add(to, removeAt(from)) }
    return copy(items = moved)
}

/**
 * [code]인 동의 현재 날씨 반영 (#243)
 *
 * 받는 동안 그 동을 지웠으면 그대로 둔다. 실패하면 날씨 없이 이름만 보인다
 */
internal fun SavedBjdListUiState.withWeather(
    code: String,
    result: Result<CurrentWeather>,
): SavedBjdListUiState {
    val weather: SavedBjdWeather = result.getOrNull()?.toWeather() ?: return this
    return copy(items = items.map { if (it.code == code) it.copy(weather = weather) else it })
}

/** 목록에 새로 들어온 동. 날씨를 받아야 하는 동이다 (#243) */
internal fun SavedBjdListUiState.newOnes(list: List<SavedBjd>): List<SavedBjd> {
    val shown: Set<String> = items.map { it.code }.toSet()
    return list.filter { it.code !in shown }
}

private fun CurrentWeather.toWeather(): SavedBjdWeather = SavedBjdWeather(
    condition = condition.toConditionState(),
    temperature = temperature.toRoundedTemperatureText(),
)

private fun SavedBjd.toItem(weather: SavedBjdWeather?): SavedBjdItem = SavedBjdItem(
    code = code,
    dongName = dongName,
    // 검색 화면과 같은 규칙. 세종처럼 시군구가 없는 곳은 시도만 쓴다
    regionLabel = listOf(doName, sigunguName).filter { it.isNotBlank() }.joinToString(" "),
    lat = lat,
    lng = lng,
    weather = weather,
)
