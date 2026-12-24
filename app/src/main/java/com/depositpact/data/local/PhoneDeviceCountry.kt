package com.depositpact.data.local

import android.content.Context
import android.telephony.TelephonyManager
import com.depositpact.domain.model.Countries
import com.depositpact.domain.repository.DeviceCountry
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

/** Uses the mobile network, then the SIM, then the phone's language settings. Needs no permission. */
class PhoneDeviceCountry @Inject constructor(@param:ApplicationContext private val context: Context) : DeviceCountry {
    override fun get(): String {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        return sequenceOf(telephony?.networkCountryIso, telephony?.simCountryIso, Locale.getDefault().country)
            .filterNotNull()
            .map { it.uppercase(Locale.ROOT) }
            .firstOrNull { it in Countries.all } ?: "US"
    }
}
