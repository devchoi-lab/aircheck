package seriouschoi.aircheck.core.resource

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * ViewModel에서 UI 텍스트를 전달하기 위한 sealed class
 * - DynamicString: 동적으로 생성된 문자열 (API 응답 등)
 * - StringResource: strings.xml 리소스 ID
 * - DateTime: 날짜·시각. 폰의 언어 설정에 맞는 표기로 화면이 그릴 때 포맷된다
 */
sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    
    class StringResource(
        @param:StringRes val resId: Int,
        vararg val args: Any
    ) : UiText()

    /**
     * 날짜·시각. 값만 들고 있다가 화면이 그릴 때 현재 로케일의 표기로 만든다.
     *
     * @param instant 보여 줄 시각
     * @param zone 어느 시간대 기준으로 보여 줄지. null이면 그릴 때의 기기 시간대를 쓴다.
     *             예보처럼 "그 지역의 시간"을 보여 줘야 하면 지역의 시간대를 반드시 넘긴다
     * @param skeleton 무엇을 보여 줄지. ICU 스켈레톤이며 순서와 구분 기호는 로케일이 정한다 (예: "Md" 날짜, "j" 시, "Mdjm" 날짜와 시각)
     */
    class DateTime(
        val instant: Instant,
        val zone: ZoneId? = null,
        val skeleton: String,
    ) : UiText()

    companion object {
        /** 값이 없을 때 보여 주는 기본 문구 */
        val Empty: UiText = DynamicString("-")
    }

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(resId, *args)
        is DateTime -> format(LocalConfiguration.current.locales[0])
    }

    /** non-Composable 컨텍스트 (Effect 처리 등)에서 사용 */
    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(resId, *args)
        is DateTime -> format(context.resources.configuration.locales[0])
    }
}

private fun UiText.DateTime.format(locale: Locale): String {
    val format = android.icu.text.DateFormat.getInstanceForSkeleton(skeleton, locale)
    // 시간대를 정하지 않았으면 기기에 설정된 시간대(ICU 기본값)를 쓴다
    format.timeZone = zone?.let { android.icu.util.TimeZone.getTimeZone(it.id) }
        ?: android.icu.util.TimeZone.getDefault()
    return format.format(Date.from(instant))
}
