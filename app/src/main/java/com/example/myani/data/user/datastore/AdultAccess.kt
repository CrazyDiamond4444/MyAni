package com.example.myani.data.user.datastore

import java.time.LocalDate

/** Whether 18+ titles are shown, and if not, what is in the way. They stay hidden unless [ALLOWED]. */
enum class AdultAccess {
    LOGGED_OUT,
    /** AniList's own setting for 18+ content is off. */
    OFF_ON_ANILIST,
    /** Everything else is fine, but the date of birth hasn't been asked for yet. */
    AGE_UNKNOWN,
    TOO_YOUNG,
    ALLOWED
}

/** [ageChecked] is null until someone entered their date of birth. Only that answer is kept, not the date. */
internal fun adultAccess(loggedIn: Boolean, onAniList: Boolean, ageChecked: Boolean?): AdultAccess = when {
    !loggedIn -> AdultAccess.LOGGED_OUT
    !onAniList -> AdultAccess.OFF_ON_ANILIST
    ageChecked == null -> AdultAccess.AGE_UNKNOWN
    ageChecked -> AdultAccess.ALLOWED
    else -> AdultAccess.TOO_YOUNG
}

internal fun isAdult(birth: LocalDate, today: LocalDate): Boolean = !birth.plusYears(18).isAfter(today)
