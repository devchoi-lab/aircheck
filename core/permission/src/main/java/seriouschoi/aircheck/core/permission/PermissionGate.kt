package seriouschoi.aircheck.core.permission

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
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
 */
@Composable
fun PermissionGate(
    permission: AppPermission,
    modifier: Modifier = Modifier,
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
            modifier = modifier,
        )
        PermissionStatus.DENIED_FOREVER -> PermissionRequestView(
            message = permission.deniedForeverMessage,
            button = R.string.permission_button_settings,
            onClick = { activity.openAppSettings() },
            modifier = modifier,
        )
    }
}

@Composable
private fun PermissionRequestView(
    @StringRes message: Int,
    @StringRes button: Int,
    onClick: () -> Unit,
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
    }
}

/*
 * 여기부터는 화면 UI 코드가 아니라 시스템 adapter 코드다 (#252).
 * 화면을 그리는 코드는 위의 PermissionRequestView뿐이고, 아래는 안드로이드 권한 시스템을 읽고
 * 부르는 일만 한다. 헥사고날의 adapter처럼 시스템 의존을 이 파일에 가둬서,
 * 게이트로 감싼 화면은 권한도 Activity도 모른다.
 *
 * ViewModel이나 주입받는 모듈로 옮기지 않는다.
 * - 허용 여부(checkSelfPermission)는 앱 Context로도 되지만,
 *   rationale과 요청 팝업(런처)은 Activity가 있어야 해서 반만 옮겨진다.
 * - ViewModel이 Activity를 들면 화면 회전 등에서 Activity가 새는(leak) 문제가 생긴다.
 */
private fun Activity.readStatus(permission: AppPermission, requested: Boolean): PermissionStatus =
    permissionStatus(
        granted = permission.permissions.any {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        },
        requested = requested,
        showRationale = permission.permissions.any {
            ActivityCompat.shouldShowRequestPermissionRationale(this, it)
        },
    )

private fun Activity.openAppSettings() {
    val intent: Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    )
    startActivity(intent)
}

private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("PermissionGate는 Activity 안에서만 쓸 수 있다")
}

@Preview(showBackground = true)
@Composable
private fun PermissionRequestPreview() = AcThemePreview {
    PermissionRequestView(
        message = R.string.permission_location_message,
        button = R.string.permission_button_allow,
        onClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun PermissionDeniedForeverPreview() = AcThemePreview {
    PermissionRequestView(
        message = R.string.permission_location_denied_forever,
        button = R.string.permission_button_settings,
        onClick = {},
    )
}
