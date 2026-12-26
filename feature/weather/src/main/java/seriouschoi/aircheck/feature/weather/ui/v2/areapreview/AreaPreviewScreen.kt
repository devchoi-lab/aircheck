package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/**
 * 고른 법정동의 날씨 미리보기 화면. (#228)
 *
 * 날씨는 [WeatherSummaryScreen]을 그대로 넣고, 위에 뒤로가기, 아래에 "추가하기" 버튼을 둔다.
 * 요약 화면은 어디에 넣어도 같은 날씨 요약이라, 저장 전 동에만 있는 버튼은 이 화면이 맡는다.
 *
 * 두 버튼은 스크롤해도 계속 보인다. 그래야 무슨 화면인지 안다.
 * 뒤로가기는 앱바 대신 날씨 위에 떠 있게 둔다. 앱바 한 줄이 스크롤하는 날씨를 가리지 않게.
 * 추가는 아이콘 대신 글자 버튼으로 둔다. 눈이 잘 안 보여도 알아보기 쉽고 엄지가 닿기 쉽다
 *
 * 값은 파라미터로 받는다. 라우트를 아는 곳은 그래프뿐이라, 내비게이션 밖에서도 띄울 수 있다.
 * 받은 값은 Show로 ViewModel에 넘기고, 요약 화면은 ViewModel 상태로 그린다.
 * 그래서 보이는 동과 저장하는 동이 늘 같다. 대신 Show가 가기 전 첫 프레임은 본문이 비는데,
 * 요약 화면도 처음엔 로딩부터라 차이가 거의 없다
 *
 * 저장 실패는 스낵바로 알린다. 다시 누르면 되는 일이라 화면을 막는 다이얼로그는 무겁고,
 * 토스트는 테마를 따르지 않는다. "다시 시도" 액션은 없다. 추가하기 버튼이 늘 보여서다
 *
 * @param code 법정동 코드. 저장할 때 쓴다
 * @param name 화면에 보여 줄 동 이름
 * @param onSaved 이 동을 저장했을 때 부른다. 다음에 무엇을 할지는 부르는 쪽이 정한다
 */
@Composable
internal fun AreaPreviewScreen(
    code: String,
    name: String,
    lat: Double,
    lng: Double,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: AreaPreviewViewModel = hiltViewModel()
    val state: AreaPreviewState? by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val saveFailedMessage: String = stringResource(R.string.area_preview_save_failed)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AreaPreviewEffect.Saved -> onSaved()
                // showSnackbar는 사라질 때까지 멈춘다. 그동안 다음 Effect를 막지 않게 따로 띄운다
                AreaPreviewEffect.SaveFailed -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(saveFailedMessage)
                }
            }
        }
    }

    LaunchedEffect(viewModel, code, name, lat, lng) {
        viewModel.onIntent(AreaPreviewIntent.Show(code, name, lat, lng))
    }

    // 앱 전체는 아직 예전 테마(AirCheckTheme)라서 이 화면만 새 테마로 감싼다
    AcTheme {
        AreaPreviewScreen(
            onBack = onBack,
            onIntent = viewModel::onIntent,
            snackbarHostState = snackbarHostState,
            modifier = modifier,
        ) { contentModifier ->
            state?.let { area ->
                WeatherSummaryScreen(
                    lat = area.lat,
                    lng = area.lng,
                    locationName = area.name,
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
private fun AreaPreviewScreen(
    onBack: () -> Unit,
    onIntent: (AreaPreviewIntent) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        // 하단 버튼 바로 위에 떠서 어느 동작이 실패했는지 바로 보인다
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // bottomBar는 시스템 여백을 스스로 처리해야 한다. 내비게이션 바 위에 버튼을 둔다
            Button(
                onClick = { onIntent(AreaPreviewIntent.AddClicked) },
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
                Text(stringResource(R.string.area_preview_add))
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
            // 스크롤하면 날씨가 밑으로 지나가므로 배경이 있는 버튼으로 둔다
            FilledTonalIconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(AcTheme.spacing.small),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.content_description_back),
                )
            }
        }
    }
}

@Preview
@Composable
private fun AreaPreviewScreenPreview() {
    AcThemePreview {
        AreaPreviewScreen(
            onBack = {},
            onIntent = {},
            snackbarHostState = remember { SnackbarHostState() },
        ) { contentModifier ->
            Box(contentModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("요약 화면 자리")
            }
        }
    }
}

/**
 * 저장에 실패했을 때 모양. 스낵바는 코루틴에서 띄워야 해서 일반 미리보기에는 안 보이고,
 * 인터랙티브 모드나 Run Preview로 열어야 보인다
 */
@Preview
@Composable
private fun AreaPreviewScreenSaveFailedPreview() {
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val message: String = stringResource(R.string.area_preview_save_failed)
    LaunchedEffect(snackbarHostState) {
        snackbarHostState.showSnackbar(message)
    }
    AcThemePreview {
        AreaPreviewScreen(
            onBack = {},
            onIntent = {},
            snackbarHostState = snackbarHostState,
        ) { contentModifier ->
            Box(contentModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("요약 화면 자리")
            }
        }
    }
}
