package seriouschoi.aircheck.core.designsystem.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.component.AcGradeBadge
import seriouschoi.aircheck.core.designsystem.component.AcGradeBadgeSize
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcIconSize
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcSpacing
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcTypography
import seriouschoi.aircheck.core.designsystem.theme.AirGradeColor

/**
 * 날씨 화면 디자인 시안. 앱 흐름에 넣지 않고 Preview로만 본다.
 *
 * internal이라 다른 모듈에서 가져다 쓸 수 없다.
 * 실제 데이터와 연결하지 않는다. 아래 Sample* 값은 화면을 보기 위한 가짜 값이다.
 */
@Composable
internal fun WeatherSampleScreen() {
    // Surface가 배경색과 그 위 글자색(onBackground)을 같이 정해 준다.
    // Modifier.background만 쓰면 글자·아이콘 기본색이 검정으로 남아 남색 배경에서 안 보인다.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = AcSpacing.ExtraLarge.dp),
            verticalArrangement = Arrangement.spacedBy(AcSpacing.ExtraLarge.dp),
        ) {
            item { CurrentSection(SampleCurrent) }
            item { HourlySection(SampleHourly) }
            item {
                Text(
                    "10일 예보",
                    Modifier.padding(horizontal = AcSpacing.ScreenHorizontal.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(SampleDaily) { DailyRow(it) }
            item { AirDetailSection(SampleAir) }
        }
    }
}

// region 상단 메인

/** 상단 메인 날씨 아이콘. 이미 커서 글자 크기를 따르지 않고 고정한다. */
private val HeroIconSize = 56.dp

@Composable
private fun CurrentSection(current: SampleCurrentWeather) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AcSpacing.ScreenHorizontal.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AcScaledIcon(
                AcIcon.Location.vector,
                contentDescription = null,
                size = AcIconSize.Medium.sp,
            )
            Spacer(Modifier.width(AcSpacing.ExtraSmall.dp))
            Text(current.location, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.size(AcSpacing.Large.dp))
        Icon(
            current.condition.icon.vector,
            contentDescription = current.condition.label,
            modifier = Modifier.size(HeroIconSize),
        )
        Text(current.condition.label, style = MaterialTheme.typography.titleMedium)
        // 화면의 대표 숫자
        Text("${current.temperature}°", style = AcTypography.Hero.style)
        // 체감온도가 없으면 줄째 숨긴다
        current.feelsLike?.let { FeelsLike(it, withLabel = true) }
        Spacer(Modifier.size(AcSpacing.Small.dp))
        Text(
            "최고 ${current.max}° / 최저 ${current.min}°",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.size(AcSpacing.Large.dp))
        AcGradeBadge(
            "공기 ${current.airGrade.label}",
            current.airGrade.color,
            size = AcGradeBadgeSize.Large,
        )
    }
}

/** 체감온도. 상단 메인에서만 "체감" 글자를 붙이고, 그 아래는 아이콘만 쓴다. */
@Composable
/** [value]가 없으면 "-". 시간별 카드는 줄을 비우면 카드마다 높이가 달라진다. */
private fun FeelsLike(value: Int?, withLabel: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AcScaledIcon(
            AcIcon.FeelsLike.vector,
            contentDescription = "체감온도",
            size = if (withLabel) AcIconSize.Medium.sp else AcIconSize.Small.sp,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            when {
                value == null -> "-"
                withLabel -> "체감 $value°"
                else -> "$value°"
            },
            style = if (withLabel) {
                MaterialTheme.typography.bodyLarge
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// endregion

// region 시간별 예보

@Composable
private fun HourlySection(hourly: List<SampleHourlyWeather>) {
    Column {
        Text(
            "시간별 예보",
            Modifier.padding(horizontal = AcSpacing.ScreenHorizontal.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.size(AcSpacing.Small.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = AcSpacing.ScreenHorizontal.dp),
            horizontalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
        ) {
            items(hourly) { HourlyItem(it) }
        }
    }
}

@Composable
private fun HourlyItem(hour: SampleHourlyWeather) {
    Card {
        Column(
            modifier = Modifier.padding(AcSpacing.Medium.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
        ) {
            Text("${hour.hour}시", style = MaterialTheme.typography.labelMedium)
            AcScaledIcon(
                hour.condition.icon.vector,
                contentDescription = hour.condition.label,
                size = AcIconSize.Large.sp,
            )
            Text("${hour.temperature}°", style = MaterialTheme.typography.titleMedium)
            FeelsLike(hour.feelsLike, withLabel = false)
        }
    }
}

// endregion

// region 일별 예보

@Composable
private fun DailyRow(day: SampleDailyWeather) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AcSpacing.ScreenHorizontal.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 글자를 키우면 요일·날짜가 넓어지므로 고정 너비 대신 최소 너비
        Column(Modifier.widthIn(min = 64.dp)) {
            Text(day.dayOfWeek, style = MaterialTheme.typography.titleSmall)
            Text(
                day.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(AcSpacing.Small.dp))
        AcScaledIcon(
            day.condition.icon.vector,
            contentDescription = day.condition.label,
            size = AcIconSize.Large.sp,
        )
        Spacer(Modifier.width(AcSpacing.Small.dp))
        // 강수확률은 있을 때만
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (day.precipitationProbability != null && day.precipitationProbability > 0) {
                AcScaledIcon(
                    AcIcon.Precipitation.vector,
                    contentDescription = "강수확률",
                    size = AcIconSize.Small.sp,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "${day.precipitationProbability}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            "${day.min}°",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(" / ", style = MaterialTheme.typography.bodyLarge)
        Text("${day.max}°", style = MaterialTheme.typography.bodyLarge)
    }
}

// endregion

// region 공기질 상세

@Composable
private fun AirDetailSection(detail: SampleAirDetail) {
    Column(Modifier.padding(horizontal = AcSpacing.ScreenHorizontal.dp)) {
        Text("공기질", style = MaterialTheme.typography.titleMedium)
        Text(
            "측정소 ${detail.station}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.size(AcSpacing.Small.dp))
        detail.items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AcSpacing.Medium.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(item.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                // 글자를 키우면 이름이 측정값까지 차서 붙어 보인다
                Spacer(Modifier.width(AcSpacing.Medium.dp))
                Text(
                    "${item.value} ${item.unit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(AcSpacing.Medium.dp))
                AcGradeBadge(item.grade.label, item.grade.color)
            }
        }
    }
}

// endregion

// region 가짜 데이터 (화면 확인용)

private enum class SampleCondition(val label: String, val icon: AcIcon) {
    CLEAR("맑음", AcIcon.Clear),
    MOSTLY_CLOUDY("구름많음", AcIcon.MostlyCloudy),
    OVERCAST("흐림", AcIcon.Overcast),
    SHOWER("소나기", AcIcon.Shower),
    RAIN("비", AcIcon.Rain),
    SNOW("눈", AcIcon.Snow),
}

private enum class SampleAirGrade(val label: String, val color: AirGradeColor) {
    GOOD("좋음", AirGradeColor.Good),
    BAD("나쁨", AirGradeColor.Bad),
    HARMFUL("유해", AirGradeColor.Harmful),
    SEVERE("심각", AirGradeColor.Severe),
}

private data class SampleCurrentWeather(
    val location: String,
    val condition: SampleCondition,
    val temperature: Int,
    val feelsLike: Int?,
    val max: Int,
    val min: Int,
    val airGrade: SampleAirGrade,
)

private data class SampleHourlyWeather(
    val hour: Int,
    val condition: SampleCondition,
    val temperature: Int,
    val feelsLike: Int?,
)

private data class SampleDailyWeather(
    val dayOfWeek: String,
    val date: String,
    val condition: SampleCondition,
    val precipitationProbability: Int?,
    val min: Int,
    val max: Int,
)

private data class SampleAirItem(
    val name: String,
    val value: String,
    val unit: String,
    val grade: SampleAirGrade,
)

private data class SampleAirDetail(val station: String, val items: List<SampleAirItem>)

private val SampleCurrent = SampleCurrentWeather(
    location = "역삼동",
    condition = SampleCondition.MOSTLY_CLOUDY,
    temperature = 3,
    feelsLike = -1,
    max = 6,
    min = -4,
    airGrade = SampleAirGrade.BAD,
)

private val SampleHourly = listOf(
    SampleHourlyWeather(15, SampleCondition.MOSTLY_CLOUDY, 3, -1),
    SampleHourlyWeather(16, SampleCondition.MOSTLY_CLOUDY, 3, null),
    SampleHourlyWeather(17, SampleCondition.OVERCAST, 2, -2),
    SampleHourlyWeather(18, SampleCondition.OVERCAST, 1, -3),
    SampleHourlyWeather(19, SampleCondition.SNOW, 0, -4),
    SampleHourlyWeather(20, SampleCondition.SNOW, -1, -5),
    SampleHourlyWeather(21, SampleCondition.OVERCAST, -1, null),
    SampleHourlyWeather(22, SampleCondition.CLEAR, -2, -6),
)

private val SampleDaily = listOf(
    SampleDailyWeather("오늘", "12.17", SampleCondition.MOSTLY_CLOUDY, 20, -4, 6),
    SampleDailyWeather("목", "12.18", SampleCondition.SNOW, 70, -6, 1),
    SampleDailyWeather("금", "12.19", SampleCondition.CLEAR, 0, -8, 0),
    SampleDailyWeather("토", "12.20", SampleCondition.CLEAR, null, -7, 2),
    SampleDailyWeather("일", "12.21", SampleCondition.OVERCAST, 30, -3, 4),
    SampleDailyWeather("월", "12.22", SampleCondition.RAIN, 60, 0, 5),
    SampleDailyWeather("화", "12.23", SampleCondition.SHOWER, 40, -1, 4),
    SampleDailyWeather("수", "12.24", SampleCondition.CLEAR, 10, -5, 3),
    SampleDailyWeather("목", "12.25", SampleCondition.MOSTLY_CLOUDY, 20, -4, 3),
    SampleDailyWeather("금", "12.26", SampleCondition.CLEAR, 0, -6, 2),
)

private val SampleAir = SampleAirDetail(
    station = "강남구",
    items = listOf(
        SampleAirItem("미세먼지 PM10", "62", "㎍/㎥", SampleAirGrade.BAD),
        SampleAirItem("초미세먼지 PM2.5", "38", "㎍/㎥", SampleAirGrade.HARMFUL),
        SampleAirItem("오존", "0.021", "ppm", SampleAirGrade.GOOD),
        SampleAirItem("이산화질소", "0.035", "ppm", SampleAirGrade.BAD),
        SampleAirItem("일산화탄소", "0.5", "ppm", SampleAirGrade.GOOD),
        SampleAirItem("아황산가스", "0.003", "ppm", SampleAirGrade.GOOD),
    ),
)

// endregion

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeatherSampleScreenPreview() {
    AcTheme {
        WeatherSampleScreen()
    }
}

@Preview(showBackground = true, heightDp = 2000)
@Composable
private fun WeatherSampleScreenFullPreview() {
    AcTheme {
        WeatherSampleScreen()
    }
}

/**
 * 글자 크기 설정별 Preview. @PreviewFontScale과 같은 크기(85%~200%)에 높이만 크게 줬다.
 * Preview는 스크롤이 안 돼서, 높이를 넉넉히 줘야 화면 전체가 한 장에 나온다.
 * 어르신이 글자를 키워 봐도 깨지지 않는지 확인한다.
 */
@Preview(name = "85%", fontScale = 0.85f, heightDp = FONT_SCALE_PREVIEW_HEIGHT)
@Preview(name = "100%", fontScale = 1f, heightDp = FONT_SCALE_PREVIEW_HEIGHT)
@Preview(name = "150%", fontScale = 1.5f, heightDp = FONT_SCALE_PREVIEW_HEIGHT)
// 200%는 화면이 길어 높이를 크게 줘야 한다. 큰 이미지는 렌더러가 못 그려서
// dpi를 160(1dp = 1px)으로 낮춰 픽셀 수를 줄였다. 배치는 dp 기준이라 결과는 같다.
@Preview(
    name = "200%",
    fontScale = 2f,
    device = "spec:width=411dp,height=3000dp,dpi=160",
)
private annotation class FullHeightFontScalePreviews

private const val FONT_SCALE_PREVIEW_HEIGHT = 4000

@FullHeightFontScalePreviews
@Composable
private fun WeatherSampleScreenFontScalePreview() {
    AcTheme {
        WeatherSampleScreen()
    }
}
