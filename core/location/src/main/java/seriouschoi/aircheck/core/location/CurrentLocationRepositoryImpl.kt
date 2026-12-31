package seriouschoi.aircheck.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.tasks.await
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fused 위치로 현재 위치를 한 번 읽는다. (#256)
 *
 * HIGH 정확도를 쓴다. BALANCED는 GPS를 쓰지 않아서, 네트워크 위치가 없으면 30초 뒤 null이다.
 * 한 번 읽고 끝나서 배터리 부담이 작다. 대략적 위치 권한만 있으면 대략적 위치가 온다.
 * 코루틴이 취소되면 위치 요청도 같이 취소한다.
 */
@Singleton
class CurrentLocationRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CurrentLocationRepository {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    // lint는 hasPermission()을 권한 확인으로 알아보지 못해서 끈다. 바로 위에서 확인한다
    // await(cancel)은 코루틴이 취소되면 위치 요청도 취소한다. 아직 실험 API라 opt-in한다
    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun current(): Result<Coordinate> = suspendRunCatching {
        if (!hasPermission()) throw SecurityException("위치 권한이 없다")
        val cancel = CancellationTokenSource()
        val location = client
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancel.token)
            .await(cancel)
            ?: error("현재 위치를 얻지 못했다")
        Coordinate(latitude = location.latitude, longitude = location.longitude)
    }

    private fun hasPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
}
