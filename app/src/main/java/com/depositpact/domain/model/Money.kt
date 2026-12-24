package com.depositpact.domain.model

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** An amount in the smallest unit of its currency: 1050 USD is $10.50, 1050 JPY is ¥1050. */
data class Money(val minorUnits: Long, val currencyCode: String) {
    fun format(locale: Locale = Locale.getDefault()): String {
        val digits = Currencies.decimals(currencyCode)
        val amount = BigDecimal.valueOf(minorUnits, digits)
        val isWhole = amount.stripTrailingZeros().scale() <= 0
        return NumberFormat.getCurrencyInstance(locale).apply {
            currency = Currency.getInstance(currencyCode)
            maximumFractionDigits = digits
            minimumFractionDigits = if (isWhole) 0 else digits
        }.format(amount)
    }

    /** Plain digits for a text field, for example "10.50" or "1200". */
    fun toInput(decimalSeparator: Char = localeDecimalSeparator()): String {
        val amount = BigDecimal.valueOf(minorUnits, Currencies.decimals(currencyCode))
        val shown = if (amount.stripTrailingZeros().scale() <= 0) amount.setScale(0) else amount
        return shown.toPlainString().replace('.', decimalSeparator)
    }

    companion object {
        private const val MAX_MAJOR_DIGITS = 12
        private const val GROUP_SIZE = 3

        fun localeDecimalSeparator(): Char = DecimalFormatSymbols.getInstance().decimalSeparator

        /**
         * Reads an amount as people type it: 1200.50, 1,200.50, 1.200,50, 1 200,50 or 1,20,000.
         * Returns null if it is not clearly an amount in this currency.
         *
         * A single separator followed by three digits is read as grouping ("1.200" is 1200), except
         * in a three-decimal currency when it is the user's own decimal separator. The form shows
         * the result as formatted money, so the user can see how it was understood.
         */
        fun parse(input: String, currencyCode: String, decimalSeparator: Char = localeDecimalSeparator()): Money? {
            val text = buildString {
                input.forEach { c ->
                    when {
                        c.isDigit() -> append(Character.digit(c, 10))
                        c == ',' || c == '.' -> append(c)
                        c == '\u066B' -> append('.') // Arabic decimal separator
                        c == '\u066C' || c == '\'' || c == '\u2019' || c.isWhitespace() || c == '\u00A0' || c == '\u202F' -> Unit
                        else -> return null
                    }
                }
            }
            val decimals = Currencies.decimals(currencyCode)
            val last = text.indexOfLast { it == ',' || it == '.' }
            val after = if (last < 0) 0 else text.length - last - 1
            val isDecimal = when {
                last < 0 -> false
                text.count { it == text[last] } > 1 -> false
                text.any { (it == ',' || it == '.') && it != text[last] } -> true
                after == GROUP_SIZE -> decimals == GROUP_SIZE && text[last] == decimalSeparator
                else -> true
            }
            val fraction = if (isDecimal) text.substring(last + 1) else ""
            val major = (if (isDecimal) text.substring(0, last) else text).filter { it.isDigit() }
            if (fraction.length > decimals || (last >= 0 && !isDecimal && after != GROUP_SIZE)) return null
            if (major.isEmpty() || major.length > MAX_MAJOR_DIGITS) return null
            return Money((major + fraction.padEnd(decimals, '0')).toLong(), currencyCode)
        }
    }
}
