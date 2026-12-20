package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.theme.AcSpacing
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/** 처음 불러오는 중. 보여 줄 내용이 아직 없을 때 화면 전체에 쓴다. */
@Composable
internal fun FullScreenLoading(modifier: Modifier = Modifier) {
    CenteredColumn(modifier) {
        CircularProgressIndicator()
        Text(
            stringResource(R.string.loading_weather_data),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** 전체 실패. 보여 줄 내용이 하나도 없을 때 화면 전체에 쓴다. */
@Composable
internal fun FullScreenError(
    message: UiText,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredColumn(modifier) {
        Text(
            message.asString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.button_retry_again)) }
    }
}

/** 일부 실패나 새로고침 실패. 받은 내용 위에 덧붙인다. */
@Composable
internal fun ErrorBanner(
    message: UiText,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier
            .fillMaxWidth()
            .padding(horizontal = AcSpacing.ScreenHorizontal.dp),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = AcSpacing.Large.dp,
                vertical = AcSpacing.ExtraSmall.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                message.asString(),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.button_retry_again)) }
        }
    }
}

@Composable
private fun CenteredColumn(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AcSpacing.ScreenHorizontal.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            AcSpacing.Large.dp,
            Alignment.CenterVertically,
        ),
    ) {
        content()
    }
}

@Preview
@Composable
private fun ErrorBannerPreview() = SectionPreview {
    ErrorBanner(UiText.StringResource(R.string.weather_summary_partial_error), onRetry = {})
}
