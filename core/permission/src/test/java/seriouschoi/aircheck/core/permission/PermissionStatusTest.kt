package seriouschoi.aircheck.core.permission

import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionStatusTest {

    @Test
    fun `허용이면 나머지 값과 상관없이 GRANTED다`() {
        assertEquals(
            PermissionStatus.GRANTED,
            permissionStatus(granted = true, requested = true, showRationale = true),
        )
    }

    @Test
    fun `rationale이 없을 때 물어본 적이 있으면 영구 거부, 없으면 묻기 전이다`() {
        assertEquals(
            PermissionStatus.DENIED_FOREVER,
            permissionStatus(granted = false, requested = true, showRationale = false),
        )
        assertEquals(
            PermissionStatus.NOT_REQUESTED,
            permissionStatus(granted = false, requested = false, showRationale = false),
        )
    }

    @Test
    fun `rationale이 있으면 다시 물을 수 있는 거부다`() {
        assertEquals(
            PermissionStatus.DENIED,
            permissionStatus(granted = false, requested = true, showRationale = true),
        )
    }
}
