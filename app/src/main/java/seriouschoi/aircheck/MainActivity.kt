package seriouschoi.aircheck

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.feature.weather.navigation.v2.WeatherV2Route
import seriouschoi.aircheck.feature.weather.navigation.v2.weatherV2Graph
import seriouschoi.aircheck.core.resource.R as CoreR

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // 앱 맨 위에서 테마와 바탕을 한 번만 정한다. 화면은 테마·바탕색을 몰라도 된다 (#274)
            AcTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val navController = rememberNavController()
                    val versionState by viewModel.versionState.collectAsState()

                    // 강제 업데이트 다이얼로그
                    if (versionState is VersionState.UpdateRequired) {
                        val updateUrl = (versionState as VersionState.UpdateRequired).updateUrl
                        AlertDialog(
                            onDismissRequest = { /* 닫기 불가 */ },
                            title = { Text(stringResource(CoreR.string.update_required_title)) },
                            text = { Text(stringResource(CoreR.string.update_required_message)) },
                            confirmButton = {
                                TextButton(onClick = {
                                    val storeUrl =
                                        "https://play.google.com/store/apps/details?id=$packageName"
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        (updateUrl ?: storeUrl).toUri(),
                                    )
                                    startActivity(intent)
                                }) {
                                    Text(stringResource(CoreR.string.update_button))
                                }
                            },
                        )
                    }

                    // 화면 전환은 여기 한 곳에서 정한다 (#311)
                    // 기본값(페이드)은 두 화면이 반투명하게 겹쳐 번쩍여 보였다
                    // 새 화면은 오른쪽에서 들어오고, 뒤로 가면 지금 화면이 오른쪽으로 나간다
                    // 뒤 화면은 1/4만 밀어서 두 화면 사이가 비지 않게 한다
                    NavHost(
                        navController = navController,
                        startDestination = WeatherV2Route.Graph,
                        enterTransition = {
                            slideIntoContainer(SlideDirection.Start)
                        },
                        exitTransition = {
                            slideOutOfContainer(SlideDirection.Start) { it / 4 }
                        },
                        popEnterTransition = {
                            slideIntoContainer(SlideDirection.End) { it / 4 }
                        },
                        popExitTransition = {
                            slideOutOfContainer(SlideDirection.End)
                        },
                        // 뒤로 가기 제스처·키는 predictive 쪽을 탄다. 기본값은 축소라서 같은 슬라이드로 맞춘다
                        predictivePopEnterTransition = {
                            slideIntoContainer(SlideDirection.End) { it / 4 }
                        },
                        predictivePopExitTransition = {
                            slideOutOfContainer(SlideDirection.End)
                        },
                    ) {
                        weatherV2Graph(navController = navController)
                    }
                }
            }
        }
    }
}
