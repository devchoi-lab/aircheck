package seriouschoi.aircheck.feature.weather.ui.v2.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/**
 * 버튼 한 개(최소 터치 크기)만큼의 폭. 이름이 오른쪽 버튼 밑으로 들어가지 않게 양옆을 이만큼 비운다.
 * 가운데 정렬이 버튼 유무와 상관없이 같은 자리에 오도록 왼쪽도 같이 비운다.
 */
private val ActionSlotWidth = 48.dp

/**
 * 날씨 페이지 맨 위 줄: 가운데 지역 이름, 오른쪽에 바깥에서 넣는 버튼([actions]) (#254)
 *
 * 날씨 내용이 아니라 페이지의 틀이다. 요약·위치 찾는 중·목록 실패가 모두 이 줄을 그려서,
 * 바깥 버튼(위치 관리 등)을 누를 수 있다. 권한 안내는 전체 화면이라 이 줄이 없다 (#270)
 *
 * - 내용과 같이 스크롤된다. 떠 있는 버튼이나 제목 줄은 날씨를 가려서 쓰지 않는다
 *
 * @param locationName null이면 이름 자리를 비운다(불러오기 시작 전)
 * @param locationIcon 이름 왼쪽 아이콘. 현재 위치 페이지는 [AcIcon.CurrentLocation]을 넘겨서
 *   저장한 동 페이지(핀)와 구별한다 (#295)
 * @param actions 버튼 한 개 기준이다. 이름 양옆을 버튼 한 개 폭만 비워서,
 *   두 개 이상 넣으면 긴 이름이 버튼 밑으로 들어갈 수 있다
 * @param indicator 이름 줄 바로 아래 가운데에 그린다. 페이저 인디케이터 자리다 (#293)
 */
@Composable
internal fun PageHeader(
    locationName: UiText?,
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    locationIcon: AcIcon = AcIcon.Location,
    indicator: @Composable () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TitleRow(locationName, locationIcon, actions)
        indicator()
    }
}

@Composable
private fun TitleRow(
    locationName: UiText?,
    locationIcon: AcIcon,
    actions: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ActionSlotWidth)
            .padding(horizontal = AcTheme.spacing.small),
    ) {
        if (locationName != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = ActionSlotWidth),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AcScaledIcon(
                    locationIcon.vector,
                    contentDescription = null,
                    size = AcTheme.iconSize.medium,
                )
                Spacer(Modifier.width(AcTheme.spacing.extraSmall))
                Text(
                    locationName.asString(),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

@Preview(name = "버튼 없음")
@Composable
private fun PageHeaderPreview() = AcThemePreview {
    PageHeader(PreviewName, actions = {})
}

@Preview(name = "현재 위치")
@Composable
private fun PageHeaderCurrentLocationPreview() = AcThemePreview {
    PageHeader(PreviewName, actions = {}, locationIcon = AcIcon.CurrentLocation)
}

@Preview(name = "버튼 있음")
@Composable
private fun PageHeaderWithActionPreview() = AcThemePreview {
    PageHeader(
        PreviewName,
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Add, stringResource(R.string.content_description_add_location))
            }
        },
    )
}

private val PreviewName: UiText = UiText.DynamicString("태평로1가")
