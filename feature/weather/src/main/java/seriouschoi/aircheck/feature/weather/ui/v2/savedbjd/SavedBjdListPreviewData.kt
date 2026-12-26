package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

/** Preview에만 쓰는 가짜 값. 실제 화면과 테스트에서는 쓰지 않는다. */
internal object SavedBjdListPreviewData {
    val items: List<SavedBjdItem> = listOf(
        SavedBjdItem("1111013700", "교동", "서울특별시 종로구"),
        SavedBjdItem("1168010100", "역삼동", "서울특별시 강남구"),
        SavedBjdItem("4311110500", "교동", "충청북도 청주시 상당구"),
    )
}
