package seriouschoi.aircheck.feature.weather.ui.v2.savedbjdpreview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/**
 * 저장한 동의 날씨 미리보기 화면. [WeatherSummaryScreen]에 하단 닫기 버튼을 얹는다 (#239)
 *
 * - 목록에서 잠깐 보는 화면이라 닫기만 한다
 * - 닫기는 하단 글자 버튼. 동 추가 미리보기와 같은 자리라 알아보기 쉽고 엄지가 닿는다
 *
 * @param dongName 읍면동 이름. 요약 화면 제목에 쓴다
 * @param onClose 닫기를 눌렀을 때 부른다
 */
@Composable
internal fun SavedBjdPreviewScreen(
    dongName: String,
    lat: Double,
    lng: Double,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SavedBjdPreviewViewModel = hiltViewModel()
    val state: SavedBjdPreviewState? by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, dongName, lat, lng) {
        viewModel.onIntent(SavedBjdPreviewIntent.Show(dongName = dongName, lat = lat, lng = lng))
    }

    // 앱 전체는 아직 예전 테마(AirCheckTheme)라서 이 화면만 새 테마로 감싼다
    AcTheme {
        SavedBjdPreviewScreen(onClose = onClose, modifier = modifier) { contentModifier ->
            state?.let { bjd ->
                WeatherSummaryScreen(
                    lat = bjd.lat,
                    lng = bjd.lng,
                    locationName = bjd.dongName,
                    modifier = contentModifier,
                )
            }
        }
    }
}

/**
 * 버튼과 본문 자리만 그린다. ViewModel을 모른다.
 *
 * 본문은 [content]로 받는다. 요약 화면은 ViewModel이 있어 미리보기에서 그릴 수 없기 때문이다
 */
@Composable
private fun SavedBjdPreviewScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            // bottomBar는 시스템 여백을 스스로 처리해야 한다. 내비게이션 바 위에 버튼을 둔다
            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                        ),
                    )
                    .padding(
                        horizontal = AcTheme.spacing.screenHorizontal,
                        vertical = AcTheme.spacing.medium,
                    ),
            ) {
                Text(stringResource(R.string.saved_bjd_preview_close))
            }
        },
    ) { innerPadding ->
        // 하단 버튼·시스템 바가 차지한 여백을 소비했다고 알린다.
        // 그래야 요약 화면 안쪽의 시스템 여백이 0이 되어 여백이 두 번 생기지 않는다
        Box(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            content(Modifier.fillMaxSize())
        }
    }
}

@Preview
@Composable
private fun SavedBjdPreviewScreenPreview() {
    AcThemePreview {
        SavedBjdPreviewScreen(onClose = {}) { contentModifier ->
            Box(contentModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("요약 화면 자리")
            }
        }
    }
}
