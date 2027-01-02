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
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/**
 * 고른 법정동의 날씨 미리보기 화면. [WeatherSummaryScreen]에 뒤로가기·추가하기를 얹는다. (#228)
 *
 * - 두 버튼은 스크롤해도 보인다. 무슨 화면인지 알게
 * - 뒤로가기는 떠 있는 버튼. 앱바 한 줄이 날씨를 가리지 않게
 * - 추가하기는 하단 글자 버튼. 알아보기 쉽고 엄지가 닿게
 * - 값은 파라미터로 받아 Show로 넘기고, 요약 화면은 ViewModel 상태로 그린다. 보이는 동 = 저장하는 동
 * - 저장 실패는 스낵바. 다시 누르면 되는 일이라 다이얼로그는 무겁다
 *
 * @param code 법정동 코드. 저장할 때 쓴다
 * @param doName 시도 이름. 저장할 때 쓴다
 * @param sigunguName 시군구 이름. 저장할 때 쓴다
 * @param dongName 읍면동 이름. 요약 화면 제목과 저장에 쓴다
 * @param onSave 저장했을 때 부른다. 다음 동작은 부르는 쪽이 정한다
 */
@Composable
internal fun AreaPreviewScreen(
    code: String,
    doName: String,
    sigunguName: String,
    dongName: String,
    lat: Double,
    lng: Double,
    onBack: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AreaPreviewViewModel = hiltViewModel(),
) {
    val state: AreaPreviewState? by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    // effect는 viewModel이 바뀔 때만 다시 시작한다. 그사이 바뀐 콜백을 놓치지 않게 최신 것을 읽는다
    val currentOnSave by rememberUpdatedState(onSave)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AreaPreviewEffect.Saved -> currentOnSave()

                // showSnackbar는 사라질 때까지 멈춘다. 그동안 다음 Effect를 막지 않게 따로 띄운다
                AreaPreviewEffect.SaveFailed -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(
                        resources.getString(R.string.area_preview_save_failed),
                    )
                }

                is AreaPreviewEffect.LimitReached -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(
                        resources.getString(R.string.area_preview_save_limit, effect.limit),
                    )
                }
            }
        }
    }

    LaunchedEffect(viewModel, code, doName, sigunguName, dongName, lat, lng) {
        viewModel.onIntent(
            AreaPreviewIntent.Show(
                code = code,
                doName = doName,
                sigunguName = sigunguName,
                dongName = dongName,
                lat = lat,
                lng = lng,
            ),
        )
    }

    AreaPreviewScreen(
        onBack = onBack,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    ) { contentModifier ->
        state?.let { area ->
            WeatherSummaryScreen(
                location = LatLng(area.lat, area.lng),
                locationName = area.dongName,
                modifier = contentModifier,
            )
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
