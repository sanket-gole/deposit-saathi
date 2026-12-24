package com.depositpact.domain.repository

import java.io.File

fun interface ReportCreator {
    /** Writes a PDF for the room and returns the file. It may be deleted at any time later. */
    suspend fun create(rentalId: String): File
}
