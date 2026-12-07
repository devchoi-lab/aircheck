package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.weather.WeatherPageError
import seriouschoi.aircheck.feature.weather.ui.v2.weather.WeatherPageIntent
import seriouschoi.aircheck.core.resource.R as CoreR

/**
 * 섹션 공통 틀. 제목과 내용을 보여 준다.
 * 내용은 로딩 중이거나 실패해도 그대로 보여 주고, 로딩 표시와 오류는 그 위아래에 덧붙인다.
 */
@Composable
internal fun SectionCard(
    title: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    error: WeatherPageError? = null,
    onIntent: (WeatherPageIntent) -> Unit = {},
    content: @Composable () -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            if (isLoading) {
                LoadingIndicator()
                Spacer(Modifier.height(12.dp))
            }
            content()
            if (error != null) {
                Spacer(Modifier.height(12.dp))
                ErrorMessage(error, onIntent)
            }
        }
    }
}

/** 페이지 전체에 해당하는 오류 */
@Composable
internal fun ErrorBanner(
    error: WeatherPageError,
    onIntent: (WeatherPageIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            ErrorMessage(error, onIntent)
        }
    }
}

@Composable
private fun LoadingIndicator() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Text(
            text = stringResource(CoreR.string.loading_weather_data),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorMessage(error: WeatherPageError, onIntent: (WeatherPageIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = error.message.asString(),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = { onIntent(error.confirmIntent) }) {
            Text(stringResource(CoreR.string.button_retry))
        }
    }
}

/** "이름  값" 한 줄 */
@Composable
internal fun LabeledValue(label: String, value: UiText, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value.asString())
    }
}
