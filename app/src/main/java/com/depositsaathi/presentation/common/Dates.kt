package com.depositsaathi.presentation.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DISPLAY_DATE = DateTimeFormatter.ofPattern("d MMM yyyy")

fun LocalDate.display(): String = format(DISPLAY_DATE)
