package com.depositpact.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.depositpact.data.local.AppDatabase
import com.depositpact.data.local.PhotoFiles
import com.depositpact.data.repository.LocalPhotoRepository
import com.depositpact.data.repository.LocalRentalRepository
import com.depositpact.domain.model.Photo
import com.depositpact.domain.model.PhotoArea
import com.depositpact.domain.model.PhotoPhase
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class LocalPhotoRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val files = PhotoFiles(context)
    private val rentals = LocalRentalRepository(database.rentalDao(), files)
    private val photos = LocalPhotoRepository(database.photoDao(), files)
    private val rental = Rental(
        "a", "IN", "Room 4", "Asha", "+919876543210", Money(5_000_000, "INR"),
        LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), Instant.ofEpochMilli(1_000),
    )

    @After
    fun close() = database.close()

    private suspend fun addPhoto(content: String): Photo {
        val file = photos.newFile("a").apply { writeText(content) }
        photos.add("a", PhotoPhase.MOVE_IN, PhotoArea.KITCHEN, file)
        return photos.observe("a").first().last()
    }

    @Test
    fun savesPhotoWithFingerprintAndNoticesChanges() = runTest {
        rentals.save(rental)
        val photo = addPhoto("abc")
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", photo.sha256)
        assertEquals(PhotoPhase.MOVE_IN to PhotoArea.KITCHEN, photo.phase to photo.area)
        assertTrue(photos.isUnchanged(photo))

        photo.file.writeText("edited")
        assertFalse(photos.isUnchanged(photo))
        photo.file.delete()
        assertFalse(photos.isUnchanged(photo))
    }

    @Test
    fun deletingPhotoRemovesItsFile() = runTest {
        rentals.save(rental)
        val photo = addPhoto("abc")
        photos.delete(photo)
        assertFalse(photo.file.exists())
        assertTrue(photos.observe("a").first().isEmpty())
    }

    @Test
    fun editingRoomKeepsPhotosAndDeletingRoomRemovesThem() = runTest {
        rentals.save(rental)
        val photo = addPhoto("abc")
        rentals.save(rental.copy(address = "Room 5"))
        assertEquals(listOf(photo), photos.observe("a").first())

        rentals.delete("a")
        assertTrue(photos.observe("a").first().isEmpty())
        assertFalse(photo.file.exists())
    }

    @Test
    fun missingFileIsNotRecorded() {
        assertThrows(IOException::class.java) {
            runTest {
                rentals.save(rental)
                photos.add("a", PhotoPhase.MOVE_IN, PhotoArea.OTHER, photos.newFile("a"))
            }
        }
    }
}
