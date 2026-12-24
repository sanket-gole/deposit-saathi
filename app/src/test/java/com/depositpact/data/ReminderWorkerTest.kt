package com.depositpact.data

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.depositpact.data.local.AppDatabase
import com.depositpact.data.local.PhotoFiles
import com.depositpact.data.reminder.ReminderNotifier
import com.depositpact.data.reminder.ReminderWorker
import com.depositpact.data.repository.LocalRentalRepository
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ReminderWorkerTest {
    private val context: Application = ApplicationProvider.getApplicationContext()
    private val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val rentals = LocalRentalRepository(database.rentalDao(), PhotoFiles(context))
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val today = LocalDate.now()
    private val rental = Rental(
        "a", "GB", "Flat 4", "Asha", "+447400123456", Money(120_000, "GBP"),
        today.minusDays(100), today.plusDays(3), Instant.ofEpochMilli(1_000),
    )

    @After
    fun close() = database.close()

    /** Runs the daily check and returns how many reminders it showed. */
    private suspend fun shownByDailyCheck(): Int {
        notifications.cancelAll()
        TestListenableWorkerBuilder<ReminderWorker>(context).setWorkerFactory(object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker =
                ReminderWorker(appContext, workerParameters, rentals, database.sentReminderDao(), ReminderNotifier(context))
        }).build().doWork()
        return shadowOf(notifications).size()
    }

    @Test
    fun showsEachReminderOnceAndAgainForANewDate() = runTest {
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        rentals.save(rental)
        assertEquals(1, shownByDailyCheck())
        assertEquals(0, shownByDailyCheck())

        rentals.save(rental.copy(moveOutDate = today.plusDays(4)))
        assertEquals(1, shownByDailyCheck())
    }

    @Test
    fun waitsForPermissionInsteadOfLosingTheReminder() = runTest {
        rentals.save(rental)
        assertEquals(0, shownByDailyCheck())
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(1, shownByDailyCheck())
    }
}
