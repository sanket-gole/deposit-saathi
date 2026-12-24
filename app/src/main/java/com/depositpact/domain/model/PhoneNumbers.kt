package com.depositpact.domain.model

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat

object PhoneNumbers {
    private val util by lazy { PhoneNumberUtil.getInstance() }

    /**
     * Returns the number in the international E.164 form (+442079460000), or null if it is not valid.
     * [countryCode] is used only when the number has no country prefix.
     */
    fun normalize(input: String, countryCode: String): String? = try {
        val number = util.parse(input, countryCode)
        if (util.isValidNumber(number)) util.format(number, PhoneNumberFormat.E164) else null
    } catch (_: NumberParseException) {
        null
    }

    /** Adds spaces for reading: +44 20 7946 0000. */
    fun display(e164: String): String = try {
        util.format(util.parse(e164, null), PhoneNumberFormat.INTERNATIONAL)
    } catch (_: NumberParseException) {
        e164
    }
}
