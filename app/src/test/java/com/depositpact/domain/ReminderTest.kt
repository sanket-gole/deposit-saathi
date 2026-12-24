package com.depositpact.domain

import com.depositpact.data.reminder.ReminderWorker
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.ReminderKind
import com.depositpact.domain.model.Rental
import com.depositpact.domain.model.reminderFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

class ReminderTest {
    private val moveOut = LocalDate.of(2026, 12, 31)
    private val rental = Rental(
        "a", "GB", "Flat 4", "Asha", "+447400123456", Money(120_000, "GBP"),
        LocalDate.of(2026, 1, 1), moveOut, Instant.ofEpochMilli(1_000),
    )

    @Test
    fun eachDayHasTheRightReminder() {
        val expected = mapOf(
            -8L to null, -7L to ReminderKind.WEEK_BEFORE, -2L to ReminderKind.WEEK_BEFORE,
            -1L to ReminderKind.DAY_BEFORE, 0L to ReminderKind.MOVE_OUT_DAY, 6L to ReminderKind.MOVE_OUT_DAY,
            7L to ReminderKind.WEEK_AFTER, 30L to ReminderKind.WEEK_AFTER, 31L to null,
        )
        expected.forEach { (day, kind) -> assertEquals("day $day", kind, rental.reminderFor(moveOut.plusDays(day))) }
    }

    @Test
    fun returnedDepositNeedsNoReminder() =
        assertNull(rental.copy(returnedOn = moveOut).reminderFor(moveOut.plusDays(7)))

    @Test
    fun firstCheckIsAtNineInTheMorning() {
        fun delay(hour: Int) = ReminderWorker.delayUntilMorning(LocalDateTime.of(2026, 1, 1, hour, 0))
        assertEquals(Duration.ofHours(1), delay(8))
        assertEquals(Duration.ofHours(24), delay(9))
        assertEquals(Duration.ofHours(11), delay(22))
    }
}
