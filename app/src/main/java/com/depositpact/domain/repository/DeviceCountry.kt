package com.depositpact.domain.repository

/** The country to suggest for a new room, as a two-letter ISO code. */
fun interface DeviceCountry {
    fun get(): String
}
