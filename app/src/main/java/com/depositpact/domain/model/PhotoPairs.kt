package com.depositpact.domain.model

/** One row of the before-and-after view. Either side can be missing, but never both. */
data class PhotoPair(val area: PhotoArea, val moveIn: Photo?, val moveOut: Photo?)

/** Pairs the first move-in photo of an area with the first move-out photo, and so on. */
fun pairPhotos(photos: List<Photo>): List<PhotoPair> = PhotoArea.entries.flatMap { area ->
    val inArea = photos.filter { it.area == area }.sortedBy { it.takenAt }
    val before = inArea.filter { it.phase == PhotoPhase.MOVE_IN }
    val after = inArea.filter { it.phase == PhotoPhase.MOVE_OUT }
    List(maxOf(before.size, after.size)) { PhotoPair(area, before.getOrNull(it), after.getOrNull(it)) }
}
