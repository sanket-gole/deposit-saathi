package com.depositsaathi.presentation.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DISPLAY_DATE = DateTimeFormatter.ofPattern("d MMM yyyy")

private val DISPLAY_TIME = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a")

fun Instant.display(): String = atZone(ZoneId.systemDefault()).format(DISPLAY_TIME)

fun LocalDate.display(): String = format(DISPLAY_DATE)
