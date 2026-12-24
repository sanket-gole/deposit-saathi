package com.depositsaathi.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.depositsaathi.data.local.AppDatabase
import com.depositsaathi.data.local.PhotoFiles
import com.depositsaathi.data.repository.LocalRentalRepository
import com.depositsaathi.domain.model.Rental
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class LocalRentalRepositoryTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(), AppDatabase::class.java,
    ).build()
    private val repository = LocalRentalRepository(database.rentalDao(), PhotoFiles(ApplicationProvider.getApplicationContext()))

    private val rental = Rental(
        id = "a", address = "Room 4", ownerName = "Asha", ownerPhone = "+919876543210", depositRupees = 50_000,
        moveInDate = LocalDate.of(2026, 1, 1), moveOutDate = LocalDate.of(2026, 12, 1),
        createdAt = Instant.ofEpochMilli(1_000),
    )

    @After
    fun close() = database.close()

    @Test
    fun savesUpdatesAndDeletes() = runTest {
        repository.save(rental)
        assertEquals(rental, repository.observe("a").first())

        val changed = rental.copy(depositRupees = 60_000)
        repository.save(changed)
        assertEquals(listOf(changed), repository.observeAll().first())

        repository.delete("a")
        assertNull(repository.observe("a").first())
    }

    @Test
    fun newestMoveInComesFirst() = runTest {
        val later = rental.copy(id = "b", moveInDate = LocalDate.of(2026, 5, 1))
        repository.save(rental)
        repository.save(later)
        assertEquals(listOf("b", "a"), repository.observeAll().first().map { it.id })
    }
}
