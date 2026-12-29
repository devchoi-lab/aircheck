package seriouschoi.aircheck.core.permission

/** [PermissionGate]가 보는 권한 상태 */
enum class PermissionStatus {
    GRANTED,

    /** 이번 화면에서 아직 묻지 않음 */
    NOT_REQUESTED,

    /** 거부했지만 다시 물을 수 있음 */
    DENIED,

    /** 다시 묻지 않음. 시스템 팝업이 안 떠서 설정으로 보내야 한다. */
    DENIED_FOREVER,
}

/**
 * 시스템 값으로 상태를 정한다.
 *
 * 묻기 전과 영구 거부는 [showRationale]이 둘 다 false라 시스템 값만으로는 구분이 안 된다.
 * 그래서 이번 화면에서 물어본 적이 있는지([requested])로 나눈다.
 * 앱을 다시 켜면 [requested]가 false라 영구 거부도 "묻기 전"으로 보이지만,
 * 버튼을 누르면 팝업 없이 바로 거부되고 그때 영구 거부로 바뀐다.
 */
internal fun permissionStatus(
    granted: Boolean,
    requested: Boolean,
    showRationale: Boolean,
): PermissionStatus = when {
    granted -> PermissionStatus.GRANTED
    showRationale -> PermissionStatus.DENIED
    requested -> PermissionStatus.DENIED_FOREVER
    else -> PermissionStatus.NOT_REQUESTED
}
