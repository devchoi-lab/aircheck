package seriouschoi.aircheck.core.permission

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R

/**
 * [permission]이 허용됐을 때만 [content]를 그린다. 화면 쪽은 권한 코드를 몰라도 된다 (#252).
 *
 * - 허용 전에는 안내와 "권한 허용" 버튼을 그린다. 화면에 들어오자마자 팝업을 띄우지 않는다.
 *   사용자가 기능을 보고 직접 누를 때 묻는다.
 * - 영구 거부면 시스템 팝업이 안 뜨므로 "설정 열기"로 앱 설정 화면을 연다.
 * - 설정에서 돌아오면(ON_RESUME) 다시 확인한다.
 *
 * [modifier]는 안내 화면에만 쓴다. 허용 후의 크기는 [content]가 정한다.
 *
 * 안내 화면은 허용할지 말지만 정하는 전체 화면이다. 메뉴 같은 다른 화면의 틀은 넣지 않는다 (#270).
 *
 * @param onDecline 권한 없이 쓸 길이 있으면 넘긴다. 안내 아래에 [AppPermission.declineLabel] 버튼이
 *   생기고, 누르면 부른다. 영구 거부여도 이 버튼으로 빠져나갈 수 있다 (#270)
 */
@Composable
fun PermissionGate(
    permission: AppPermission,
    modifier: Modifier = Modifier,
    onDecline: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    // 권한이 바뀌면 이전 권한의 "물어본 적 있음"·상태를 이어 쓰면 안 돼서 키로 둔다
    var requested by rememberSaveable(permission) { mutableStateOf(false) }
    var status by remember(permission) {
        mutableStateOf(activity.readStatus(permission, requested))
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        requested = true
        status = activity.readStatus(permission, requested = true)
    }
    LifecycleResumeEffect(permission) {
        status = activity.readStatus(permission, requested)
        onPauseOrDispose { }
    }

    when (status) {
        PermissionStatus.GRANTED -> content()

        PermissionStatus.NOT_REQUESTED, PermissionStatus.DENIED -> PermissionRequestView(
            message = permission.message,
            button = R.string.permission_button_allow,
            onClick = { launcher.launch(permission.permissions.toTypedArray()) },
            declineLabel = permission.declineLabel,
            onDecline = onDecline,
            modifier = modifier,
        )

        PermissionStatus.DENIED_FOREVER -> PermissionRequestView(
            message = permission.deniedForeverMessage,
            button = R.string.permission_button_settings,
            onClick = { activity.openAppSettings() },
            declineLabel = permission.declineLabel,
            onDecline = onDecline,
            modifier = modifier,
        )
    }
}

@Composable
private fun PermissionRequestView(
    @StringRes message: Int,
    @StringRes button: Int,
    onClick: () -> Unit,
    @StringRes declineLabel: Int,
    onDecline: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AcTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(
            AcTheme.spacing.large,
            Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(message),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onClick) { Text(stringResource(button)) }
        if (onDecline != null) {
            TextButton(onClick = onDecline) { Text(stringResource(declineLabel)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionRequestPreview() = AcThemePreview {
    PermissionRequestView(
        message = R.string.permission_location_message,
        button = R.string.permission_button_allow,
        onClick = {},
        declineLabel = R.string.permission_location_decline,
        onDecline = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun PermissionDeniedForeverPreview() = AcThemePreview {
    PermissionRequestView(
        message = R.string.permission_location_denied_forever,
        button = R.string.permission_button_settings,
        onClick = {},
        declineLabel = R.string.permission_location_decline,
        onDecline = null,
    )
}
