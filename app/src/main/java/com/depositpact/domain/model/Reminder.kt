package com.depositpact.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** The names are saved in the database, so do not rename them. */
enum class ReminderKind { WEEK_BEFORE, DAY_BEFORE, MOVE_OUT_DAY, WEEK_AFTER }

/**
 * The reminder that fits today, or null. Each kind covers a span of days rather than one day, so a
 * phone that was switched off still shows it late, and never shows two at once.
 */
fun Rental.reminderFor(today: LocalDate): ReminderKind? {
    if (returnedOn != null) return null
    return when (ChronoUnit.DAYS.between(today, moveOutDate)) {
        in 2..7 -> ReminderKind.WEEK_BEFORE
        1L -> ReminderKind.DAY_BEFORE
        in -6..0 -> ReminderKind.MOVE_OUT_DAY
        in -30..-7 -> ReminderKind.WEEK_AFTER
        else -> null
    }
}
