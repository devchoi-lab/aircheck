package seriouschoi.aircheck.feature.weather.ui.v2.common

import java.time.Duration
import java.time.Instant

/**
 * 받은 지 이만큼 지나면 페이지에 돌아왔을 때 다시 받는다 (#306).
 *
 * 에어코리아 대기질과 기상청 실황은 한 시간마다 새로 나온다. 그 절반으로 두면, 페이지를 넘길 때마다
 * 부르지 않으면서도 새로 나온 값이 늦어도 30분 안에 보인다.
 *
 * 도메인 규칙이 아니라 날씨 화면의 정책이라 여기 둔다. 날씨 값이 맞는지가 아니라 "돌아온 화면이 다시
 * 받을지"를 정하는 값이고, 다른 화면(위젯, 알림)은 다른 기준을 쓸 수 있다.
 * 법정동과 현재 위치 ViewModel이 같이 쓴다 (#310).
 */
internal val RELOAD_AFTER: Duration = Duration.ofMinutes(30)

/**
 * [now] 기준으로 빠짐없이 받은 지 [RELOAD_AFTER]가 안 지났으면 true. 다시 받지 않아도 된다
 *
 * @param loadedAt 빠짐없이 받은 요청을 보낸 시각. 못 받았으면 null이라 늘 다시 받는다
 */
internal fun isFresh(loadedAt: Instant?, now: Instant): Boolean =
    loadedAt != null && Duration.between(loadedAt, now) < RELOAD_AFTER
