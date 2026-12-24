package com.depositpact.data.report

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.StringRes
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import com.depositpact.R
import com.depositpact.domain.model.Countries
import com.depositpact.domain.model.PhoneNumbers
import com.depositpact.domain.model.Photo
import com.depositpact.domain.model.Rental
import com.depositpact.domain.model.Settlement
import com.depositpact.domain.model.pairPhotos
import com.depositpact.domain.repository.PhotoRepository
import com.depositpact.domain.repository.RentalRepository
import com.depositpact.domain.repository.ReportCreator
import com.depositpact.domain.repository.SettlementRepository
import com.depositpact.text.display
import com.depositpact.text.label
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import javax.inject.Inject

class PdfReportCreator @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val rentals: RentalRepository,
    private val photos: PhotoRepository,
    private val settlements: SettlementRepository,
) : ReportCreator {

    override suspend fun create(rentalId: String): File = withContext(Dispatchers.Default) {
        val rental = checkNotNull(rentals.observe(rentalId).first()) { "Room not found" }
        val settlement = Settlement(rental.deposit, settlements.observeCuts(rentalId).first())
        val pictures = pairPhotos(photos.observe(rentalId).first())

        val folder = folder(context)
        folder.deleteRecursively() // Keep only the newest report; they contain private photos.
        folder.mkdirs()
        val file = File(folder, "DepositPact-report.pdf")

        val loader = ImageLoader.Builder(context).memoryCache(null).diskCache(null).build()
        try {
            PdfWriter(text(R.string.report_footer)).use { pdf ->
                writeSummary(pdf, rental, settlement)
                if (pictures.isNotEmpty()) {
                    pdf.gap()
                    pdf.text(text(R.string.photos_title), size = 15f, bold = true)
                }
                pictures.forEach { pair ->
                    pdf.pictures(
                        text(pair.area.label),
                        picture(loader, pair.moveIn, R.string.phase_move_in),
                        picture(loader, pair.moveOut, R.string.phase_move_out),
                    )
                }
                withContext(Dispatchers.IO) { file.outputStream().use(pdf::writeTo) }
            }
        } finally {
            loader.shutdown()
        }
        file
    }

    private fun writeSummary(pdf: PdfWriter, rental: Rental, settlement: Settlement) {
        pdf.text(text(R.string.report_title), size = 20f, bold = true)
        pdf.text(text(R.string.report_created, Instant.now().display()), size = 9f, gapAfter = 12f)

        pdf.row(text(R.string.field_address), rental.address)
        pdf.row(text(R.string.field_country), Countries.name(rental.countryCode))
        pdf.row(text(R.string.field_move_in), rental.moveInDate.display())
        pdf.row(text(R.string.field_move_out), rental.moveOutDate.display())
        pdf.row(text(R.string.field_owner_name), rental.ownerName)
        pdf.row(text(R.string.field_owner_phone), PhoneNumbers.display(rental.ownerPhone))
        pdf.gap()

        pdf.text(text(R.string.settlement_title), size = 15f, bold = true)
        pdf.row(text(R.string.field_deposit), rental.deposit.format())
        settlement.cuts.forEach { pdf.row(it.reason, it.amount.copy(minorUnits = -it.amount.minorUnits).format()) }
        pdf.row(text(R.string.to_return), settlement.toReturn.format(), bold = true)
        pdf.text(
            rental.returnedOn?.let { text(R.string.returned_on, it.display()) } ?: text(R.string.report_not_returned),
        )
        pdf.gap()
        pdf.text(text(R.string.report_not_confirmed), size = 9f)
    }

    private suspend fun picture(loader: ImageLoader, photo: Photo?, @StringRes phase: Int): PdfWriter.Picture {
        if (photo == null) return PdfWriter.Picture(null, "${text(phase)}: ${text(R.string.photos_missing)}")
        val unchanged = photos.isUnchanged(photo)
        val caption = buildString {
            appendLine("${text(phase)}: ${text(R.string.photo_taken, photo.takenAt.display())}")
            if (!unchanged) appendLine(text(R.string.photo_changed))
            append("SHA-256 ${photo.sha256}")
        }
        return PdfWriter.Picture(load(loader, photo.file), caption, warning = !unchanged)
    }

    /** Loads a small, correctly turned copy: full-size photos would make the PDF too big to send. */
    private suspend fun load(loader: ImageLoader, file: File): Bitmap? {
        val request = ImageRequest.Builder(context)
            .data(file)
            .size(PICTURE_PIXELS)
            .precision(Precision.EXACT)
            .allowHardware(false)
            .build()
        return loader.execute(request).image?.toBitmap()
    }

    private fun text(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

    companion object {
        private const val PICTURE_PIXELS = 720

        /** Must match res/xml/file_paths.xml. */
        fun folder(context: Context) = File(context.cacheDir, "reports")
    }
}
