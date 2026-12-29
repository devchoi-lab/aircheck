package seriouschoi.aircheck.core.permission

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/*
 * 화면 UI 코드가 아니라 안드로이드 권한 시스템을 읽고 부르는 adapter 코드다 (#252).
 * 헥사고날의 adapter처럼 시스템 의존을 이 파일에 모아서,
 * PermissionGate는 흐름과 화면만 다루고, 게이트로 감싼 화면은 권한도 Activity도 모른다.
 *
 * ViewModel이나 주입받는 모듈로 옮기지 않는다.
 * - 허용 여부(checkSelfPermission)는 앱 Context로도 되지만,
 *   rationale과 요청 팝업(런처)은 Activity가 있어야 해서 반만 옮겨진다.
 * - ViewModel이 Activity를 들면 화면 회전 등에서 Activity가 새는(leak) 문제가 생긴다.
 */

internal fun Activity.readStatus(permission: AppPermission, requested: Boolean): PermissionStatus =
    permissionStatus(
        granted = permission.permissions.any {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        },
        requested = requested,
        showRationale = permission.permissions.any {
            ActivityCompat.shouldShowRequestPermissionRationale(this, it)
        },
    )

internal fun Activity.openAppSettings() {
    val intent: Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    )
    startActivity(intent)
}

internal tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("PermissionGate는 Activity 안에서만 쓸 수 있다")
}
