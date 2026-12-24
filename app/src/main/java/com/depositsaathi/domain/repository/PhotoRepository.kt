package com.depositsaathi.domain.repository

import com.depositsaathi.domain.model.Photo
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase
import kotlinx.coroutines.flow.Flow
import java.io.File

interface PhotoRepository {
    fun observe(rentalId: String): Flow<List<Photo>>
    suspend fun get(id: String): Photo?

    /** An empty file for the camera to write to. Pass it to [add] or [discard] afterwards. */
    suspend fun newFile(rentalId: String): File
    suspend fun add(rentalId: String, phase: PhotoPhase, area: PhotoArea, file: File)
    suspend fun discard(file: File)
    suspend fun delete(photo: Photo)

    /** True if the file still has the fingerprint it had when it was taken. */
    suspend fun isUnchanged(photo: Photo): Boolean
}
