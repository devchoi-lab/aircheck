package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import seriouschoi.aircheck.core.resource.toTemperatureText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState

/** Preview에만 쓰는 가짜 값. 실제 화면과 테스트에서는 쓰지 않는다. */
internal object SavedBjdListPreviewData {
    val items: List<SavedBjdItem> = listOf(
        item("1111013700", "교동", "서울특별시 종로구", weather(ConditionState.CLEAR, -3)),
        item("1168010100", "역삼동", "서울특별시 강남구", weather(ConditionState.SNOW, -1)),
        // 날씨를 아직 못 받았거나 받지 못한 줄
        item("4311110500", "교동", "충청북도 청주시 상당구", weather = null),
    )

    // 좌표는 화면에 안 보여서 아무 값이나 둔다
    private fun item(code: String, dong: String, region: String, weather: SavedBjdWeather?) =
        SavedBjdItem(code, dong, region, lat = 37.5, lng = 127.0, weather = weather)

    private fun weather(condition: ConditionState, temperature: Int): SavedBjdWeather =
        SavedBjdWeather(condition, temperature.toTemperatureText())
}
