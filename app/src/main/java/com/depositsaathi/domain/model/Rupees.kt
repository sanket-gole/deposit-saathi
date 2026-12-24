package com.depositsaathi.domain.model

/** Formats with Indian digit grouping: 120000 becomes ₹1,20,000. */
fun formatRupees(amount: Long): String {
    val digits = amount.toString().removePrefix("-")
    val lastThree = digits.takeLast(3)
    val rest = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
    val sign = if (amount < 0) "-" else ""
    return if (rest.isEmpty()) "$sign₹$lastThree" else "$sign₹$rest,$lastThree"
}
