package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.feature.weather.ui.v2.weather.SectionState

/** 섹션 공통 틀. 제목을 보여 주고, 상태에 따라 로딩·실패 문구 또는 내용을 보여 준다. */
@Composable
internal fun <T> SectionCard(
    title: String,
    state: SectionState<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            when (state) {
                SectionState.Loading -> Text("불러오는 중...")
                SectionState.Failure -> Text("불러오지 못했어요")
                is SectionState.Success -> content(state.data)
            }
        }
    }
}

/** "이름  값" 한 줄 */
@Composable
internal fun LabeledValue(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value)
    }
}
