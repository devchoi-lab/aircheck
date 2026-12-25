package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

/** Preview에만 쓰는 가짜 값. 실제 화면과 테스트에서는 쓰지 않는다. */
internal object BjdSearchPreviewData {
    val items: List<BjdAreaItem> = listOf(
        BjdAreaItem("1111013700", "교동", "서울특별시 종로구"),
        BjdAreaItem("4215010100", "교동", "강원특별자치도 강릉시"),
        BjdAreaItem("3611011900", "교동", "세종특별자치시"),
    )
}
