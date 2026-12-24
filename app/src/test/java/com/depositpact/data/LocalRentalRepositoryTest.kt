package com.depositpact.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.depositpact.data.local.AppDatabase
import com.depositpact.data.local.PhotoFiles
import com.depositpact.data.repository.LocalRentalRepository
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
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
        id = "a", countryCode = "GB", address = "Room 4", ownerName = "Asha", ownerPhone = "+919876543210", deposit = Money(120_050, "GBP"),
        moveInDate = LocalDate.of(2026, 1, 1), moveOutDate = LocalDate.of(2026, 12, 1),
        createdAt = Instant.ofEpochMilli(1_000),
    )

    @After
    fun close() = database.close()

    @Test
    fun savesUpdatesAndDeletes() = runTest {
        repository.save(rental)
        assertEquals(rental, repository.observe("a").first())

        val changed = rental.copy(deposit = Money(5, "KWD"))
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
