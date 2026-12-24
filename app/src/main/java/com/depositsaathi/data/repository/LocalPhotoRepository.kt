package com.depositsaathi.data.repository

import com.depositsaathi.data.local.PhotoDao
import com.depositsaathi.data.local.PhotoEntity
import com.depositsaathi.data.local.PhotoFiles
import com.depositsaathi.domain.model.Photo
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase
import com.depositsaathi.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class LocalPhotoRepository @Inject constructor(
    private val dao: PhotoDao,
    private val files: PhotoFiles,
) : PhotoRepository {
    override fun observe(rentalId: String): Flow<List<Photo>> =
        dao.observe(rentalId).map { list -> list.map { it.toDomain() } }

    override suspend fun get(id: String): Photo? = dao.get(id)?.toDomain()

    override suspend fun newFile(rentalId: String): File = files.create(rentalId)

    override suspend fun add(rentalId: String, phase: PhotoPhase, area: PhotoArea, file: File) {
        val sha256 = files.sha256(file) ?: throw IOException("Photo file is missing")
        dao.insert(
            PhotoEntity(
                id = UUID.randomUUID().toString(),
                rentalId = rentalId,
                phase = phase,
                area = area,
                fileName = file.name,
                takenAtMillis = Instant.now().toEpochMilli(),
                sha256 = sha256,
            ),
        )
    }

    override suspend fun discard(file: File) = files.delete(file)

    override suspend fun delete(photo: Photo) {
        dao.delete(photo.id)
        files.delete(photo.file)
    }

    override suspend fun isUnchanged(photo: Photo): Boolean = files.sha256(photo.file) == photo.sha256

    private fun PhotoEntity.toDomain() = Photo(
        id = id,
        rentalId = rentalId,
        phase = phase,
        area = area,
        file = files.file(rentalId, fileName),
        takenAt = Instant.ofEpochMilli(takenAtMillis),
        sha256 = sha256,
    )
}
