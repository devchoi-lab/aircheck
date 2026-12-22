package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/** 글자를 키우면 문구가 여러 줄이 되므로 고정 높이 대신 최소 높이로 쓴다. */
private val EmptyNoticeMinHeight = 96.dp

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

/**
 * 전체 실패. 보여 줄 내용이 하나도 없을 때 화면 전체에 쓴다.
 *
 * @param locationName 어느 지역을 못 불러왔는지. 모르면 null이고 숨긴다
 */
@Composable
internal fun FullScreenError(
    locationName: UiText?,
    message: UiText,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredColumn(modifier) {
        if (locationName != null) {
            Text(locationName.asString(), style = MaterialTheme.typography.titleMedium)
        }
        Text(
            message.asString(),
            style = MaterialTheme.typography.bodyLarge,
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
            .padding(horizontal = AcTheme.spacing.screenHorizontal),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = AcTheme.spacing.large,
                vertical = AcTheme.spacing.extraSmall,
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

/**
 * 목록 하나가 비었을 때 그 자리에 쓰는 안내.
 *
 * 못 받은 건지 원래 없는 건지 화면은 구분하지 못하므로, 문구는 둘 다 맞는 말로 쓴다.
 * 다시 시도는 [ErrorBanner]에 있어 여기에는 두지 않는다.
 */
@Composable
internal fun EmptyNotice(message: String, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = EmptyNoticeMinHeight)
                .padding(AcTheme.spacing.large),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CenteredColumn(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AcTheme.spacing.screenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            AcTheme.spacing.large,
            Alignment.CenterVertically,
        ),
    ) {
        content()
    }
}

@Preview
@Composable
private fun ErrorBannerPreview() = AcThemePreview {
    ErrorBanner(UiText.StringResource(R.string.weather_summary_partial_error), onRetry = {})
}

@Preview
@Composable
private fun LoadingPreview() = AcThemePreview {
    FullScreenLoading()
}

@Preview
@Composable
private fun FullScreenErrorPreview() = AcThemePreview {
    FullScreenError(
        locationName = UiText.DynamicString("역삼동"),
        message = UiText.StringResource(R.string.weather_summary_error),
        onRetry = {

        },
    )
}
