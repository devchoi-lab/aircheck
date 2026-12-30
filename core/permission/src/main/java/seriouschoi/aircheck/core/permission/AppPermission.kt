package seriouschoi.aircheck.core.permission

import android.Manifest
import androidx.annotation.StringRes
import seriouschoi.aircheck.core.resource.R

/**
 * [PermissionGate]가 요청하는 권한 묶음.
 * 묶음 안의 권한이 하나라도 허용되면 허용으로 본다 (#252).
 */
enum class AppPermission(
    val permissions: List<String>,
    /** 묻기 전이나 한 번 거부했을 때 안내 */
    @param:StringRes val message: Int,
    /** 다시 묻지 않음(영구 거부)일 때 안내 */
    @param:StringRes val deniedForeverMessage: Int,
    /** 권한 없이 쓰는 길로 가는 버튼. [PermissionGate]에 onDecline을 넘길 때만 보인다 (#270) */
    @param:StringRes val declineLabel: Int,
) {
    /** 대략 위치만 허용해도 된다. 동 단위 날씨라 정밀 위치가 필요 없다. */
    Location(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ),
        message = R.string.permission_location_message,
        deniedForeverMessage = R.string.permission_location_denied_forever,
        declineLabel = R.string.permission_location_decline,
    ),
}
