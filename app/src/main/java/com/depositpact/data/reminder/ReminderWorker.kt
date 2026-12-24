package com.depositpact.data.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.depositpact.data.local.SentReminderDao
import com.depositpact.data.local.SentReminderEntity
import com.depositpact.domain.model.reminderFor
import com.depositpact.domain.repository.RentalRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Looks once a day whether any room needs a reminder. */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val rentals: RentalRepository,
    private val sent: SentReminderDao,
    private val notifier: ReminderNotifier,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        rentals.observeAll().first().forEach { rental ->
            val kind = rental.reminderFor(today) ?: return@forEach
            val moveOut = rental.moveOutDate.toEpochDay()
            if (!sent.wasSent(rental.id, moveOut, kind) && notifier.show(rental, kind, today)) {
                sent.insert(SentReminderEntity(rental.id, moveOut, kind))
            }
        }
        return Result.success()
    }

    companion object {
        private const val NAME = "move-out-reminders"
        private val TIME_OF_DAY = LocalTime.of(9, 0)

        /** Safe to call at every start: an existing schedule is kept, also after a phone restart. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(Duration.ofDays(1))
                .setInitialDelay(delayUntilMorning(LocalDateTime.now()))
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun delayUntilMorning(now: LocalDateTime): Duration {
            val today = now.toLocalDate().atTime(TIME_OF_DAY)
            return Duration.between(now, if (now < today) today else today.plusDays(1))
        }
    }
}
