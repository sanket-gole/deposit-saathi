package com.depositpact.data.local

import android.content.Context
import com.depositpact.data.report.PdfReportCreator
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject

/** Photo files in the app's private storage, one folder per rental. */
class PhotoFiles @Inject constructor(@ApplicationContext context: Context) {
    private val root = File(context.filesDir, "photos")
    private val reports = PdfReportCreator.folder(context)

    fun file(rentalId: String, name: String) = File(File(root, rentalId), name)

    suspend fun create(rentalId: String): File = withContext(Dispatchers.IO) {
        file(rentalId, "${UUID.randomUUID()}.jpg").also { it.parentFile?.mkdirs() }
    }

    suspend fun delete(file: File) = withContext(Dispatchers.IO) { file.delete(); Unit }

    /** Also removes the last PDF report, which may hold copies of these photos. */
    suspend fun deleteAll(rentalId: String) = withContext(Dispatchers.IO) {
        File(root, rentalId).deleteRecursively()
        reports.deleteRecursively()
        Unit
    }

    /** Returns null if the file does not exist. */
    suspend fun sha256(file: File): String? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        val digest = MessageDigest.getInstance("SHA-256")
        DigestInputStream(file.inputStream(), digest).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (input.read(buffer) != -1) Unit
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }
}
