package com.depositsaathi.domain.usecase

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.depositsaathi.domain.model.Agreement
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SendOwnerLinkUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    // Opens the WhatsApp share sheet with a pre-filled agreement link.
    // The link points to a lightweight web page where the owner taps "I agree".
    operator fun invoke(agreement: Agreement, ownerPhone: String) {
        val link = "https://depositsaathi.app/agree?token=${agreement.token}"
        val message = """
            Namaste! I have added the deposit details for ${agreement.propertyAddress}.
            Deposit amount: ₹${agreement.depositAmount}
            Please tap the link to view the photos and confirm: $link
        """.trimIndent()

        val whatsAppUri = Uri.parse("https://wa.me/$ownerPhone?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, whatsAppUri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}
