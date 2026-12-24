package com.depositsaathi.domain.model

import java.io.File
import java.time.Instant

enum class PhotoPhase { MOVE_IN, MOVE_OUT }

enum class PhotoArea { LIVING, BEDROOM, KITCHEN, BATHROOM, BALCONY, OTHER }

data class Photo(
    val id: String,
    val rentalId: String,
    val phase: PhotoPhase,
    val area: PhotoArea,
    val file: File,
    /** From the phone's clock, so the user could have changed it. */
    val takenAt: Instant,
    /** Fingerprint of the file as the camera saved it. */
    val sha256: String,
)
