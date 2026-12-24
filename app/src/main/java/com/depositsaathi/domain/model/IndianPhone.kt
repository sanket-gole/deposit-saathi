package com.depositsaathi.domain.model

object IndianPhone {
    private val MOBILE = Regex("[6-9][0-9]{9}")

    /** Returns the number as +91XXXXXXXXXX, or null if it is not an Indian mobile number. */
    fun normalize(input: String): String? {
        val compact = input.filterNot { it.isWhitespace() || it in "-()." }
        val number = when {
            compact.startsWith("+91") -> compact.drop(3)
            compact.length == 12 && compact.startsWith("91") -> compact.drop(2)
            compact.length == 11 && compact.startsWith("0") -> compact.drop(1)
            else -> compact
        }
        return if (MOBILE.matches(number)) "+91$number" else null
    }
}
