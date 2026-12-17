package seriouschoi.aircheck.core.designsystem.icon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.FilterDrama
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.theme.AcTheme

/**
 * 앱에서 쓰는 아이콘. 화면은 Material 아이콘을 직접 쓰지 않고 여기 이름으로 쓴다.
 *
 * 지금은 디자이너가 없어 Material 아이콘을 임시로 붙였다.
 * 아이콘을 바꿀 때는 이 파일만 고치면 된다.
 * enum이라 추가한 아이콘은 아래 목록 Preview에 자동으로 나온다.
 */
enum class AcIcon(val vector: ImageVector) {
    Location(Icons.Outlined.LocationOn),

    /** 체감온도. 상단 메인에서 "체감" 글자와 같이 보여 뜻을 익히고, 시간별에서는 아이콘만 쓴다. */
    FeelsLike(Icons.Outlined.Person),

    /** 강수확률 */
    Precipitation(Icons.Outlined.WaterDrop),

    Clear(Icons.Outlined.WbSunny),
    MostlyCloudy(Icons.Outlined.FilterDrama),
    Overcast(Icons.Outlined.Cloud),
    Shower(Icons.Outlined.Umbrella),
    Rain(Icons.Outlined.Grain),
    Snow(Icons.Outlined.AcUnit),
    RainSnow(Icons.Outlined.AcUnit),
    UnknownWeather(Icons.Outlined.QuestionMark),
}

@Preview(name = "아이콘 목록", heightDp = 480)
@Composable
private fun AcIconPreview() {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(AcIcon.entries) { icon ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            icon.vector,
                            contentDescription = icon.name,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(icon.name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
