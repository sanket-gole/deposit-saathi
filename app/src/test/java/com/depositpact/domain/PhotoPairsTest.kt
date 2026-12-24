package com.depositpact.domain

import com.depositpact.domain.model.Photo
import com.depositpact.domain.model.PhotoArea
import com.depositpact.domain.model.PhotoPhase
import com.depositpact.domain.model.pairPhotos
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.time.Instant

class PhotoPairsTest {
    private fun photo(id: String, phase: PhotoPhase, area: PhotoArea, time: Long) =
        Photo(id, "a", phase, area, File(id), Instant.ofEpochMilli(time), "")

    @Test
    fun pairsByAreaInOrderOfTimeAndKeepsUnmatchedPhotos() {
        val pairs = pairPhotos(
            listOf(
                photo("k-out", PhotoPhase.MOVE_OUT, PhotoArea.KITCHEN, 90),
                photo("b-in-2", PhotoPhase.MOVE_IN, PhotoArea.BEDROOM, 20),
                photo("b-out", PhotoPhase.MOVE_OUT, PhotoArea.BEDROOM, 80),
                photo("b-in-1", PhotoPhase.MOVE_IN, PhotoArea.BEDROOM, 10),
            ),
        )
        assertEquals(
            listOf(
                Triple(PhotoArea.BEDROOM, "b-in-1", "b-out"),
                Triple(PhotoArea.BEDROOM, "b-in-2", null),
                Triple(PhotoArea.KITCHEN, null, "k-out"),
            ),
            pairs.map { Triple(it.area, it.moveIn?.id, it.moveOut?.id) },
        )
    }

    @Test
    fun noPhotosGiveNoRows() = assertEquals(0, pairPhotos(emptyList()).size)
}
