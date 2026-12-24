package com.depositpact.domain.model

import java.util.Currency
import java.util.Locale

object Currencies {
    // Fixed here, not read from the phone: Android versions disagree about some currencies, and a
    // different answer would change the value of an amount that is already saved.
    private val NO_DECIMALS = setOf(
        "BIF", "CLP", "DJF", "GNF", "ISK", "JPY", "KMF", "KRW", "PYG", "RWF", "UGX", "VND", "VUV", "XAF", "XOF", "XPF",
    )
    private val THREE_DECIMALS = setOf("BHD", "IQD", "JOD", "KWD", "LYD", "OMR", "TND")
    private const val FALLBACK = "USD"

    fun decimals(code: String): Int = when (code) {
        in NO_DECIMALS -> 0
        in THREE_DECIMALS -> 3
        else -> 2
    }

    fun ofCountry(countryCode: String): String = find(countryCode) ?: FALLBACK

    /** Every currency that some country uses today. */
    val all: List<String> by lazy { Countries.all.mapNotNull(::find).distinct().sorted() }

    private fun find(countryCode: String): String? =
        runCatching { Currency.getInstance(region(countryCode))?.currencyCode }.getOrNull()
}

object Countries {
    val all: List<String> by lazy { Locale.getISOCountries().toList() }

    fun name(code: String, locale: Locale = Locale.getDefault()): String = region(code).getDisplayCountry(locale)
}

private fun region(countryCode: String): Locale = Locale.Builder().setRegion(countryCode).build()
