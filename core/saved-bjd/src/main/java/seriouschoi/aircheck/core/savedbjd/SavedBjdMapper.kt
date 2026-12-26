package seriouschoi.aircheck.core.savedbjd

import seriouschoi.aircheck.core.database.SavedBjdEntity
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd

internal fun SavedBjd.toEntity(): SavedBjdEntity =
    SavedBjdEntity(code = code, name = name, lat = lat, lng = lng)

internal fun SavedBjdEntity.toDomain(): SavedBjd =
    SavedBjd(code = code, name = name, lat = lat, lng = lng)
