package com.depositpact.domain

import com.depositpact.domain.model.Currencies
import com.depositpact.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class MoneyTest {
    private fun parse(text: String, currency: String, separator: Char = '.') =
        Money.parse(text, currency, separator)?.minorUnits

    @Test
    fun readsTheWaysPeopleWriteAmounts() {
        listOf("1200.50", "1200,50", "1200.5", "1,200.50", "1.200,50", "1 200,50", "1\u202F200,50", "1'200.50").forEach {
            assertEquals(it, 120_050L, parse(it, "EUR"))
        }
        listOf("120000", "1,20,000", "120,000", "120.000", "120000.").forEach {
            assertEquals(it, 12_000_000L, parse(it, "INR"))
        }
        assertEquals(120_050L, parse("١٢٠٠٫٥٠", "EGP"))
    }

    @Test
    fun followsTheDecimalsOfTheCurrency() {
        assertEquals(1_200L, parse("1,200", "JPY"))
        assertNull(parse("1200.50", "JPY"))
        assertNull(parse("12.3456", "KWD"))
        assertEquals(1_250L, parse("1.250", "KWD", separator = '.'))
        assertEquals(1_250_000L, parse("1,250", "KWD", separator = '.'))
    }

    @Test
    fun rejectsWhatIsNotAnAmount() {
        listOf("", ".", "abc", "-5", "$5", "1,2,3", "12.345,678", "9999999999999").forEach { assertNull(it, parse(it, "USD")) }
    }

    @Test
    fun formatsForTheLocale() {
        fun show(money: Money, locale: Locale) = money.format(locale).replace('\u00A0', ' ')
        assertEquals("$1,200", show(Money(120_000, "USD"), Locale.US))
        assertEquals("$1,200.50", show(Money(120_050, "USD"), Locale.US))
        assertEquals("1.200,50 €", show(Money(120_050, "EUR"), Locale.GERMANY))
        assertTrue(show(Money(5_000, "JPY"), Locale.US).endsWith("5,000"))
        assertTrue(show(Money(1_250, "KWD"), Locale.US).endsWith("1.250"))
    }

    @Test
    fun everyCurrencySurvivesEditing() {
        assertTrue(Currencies.all.size > 140)
        Currencies.all.forEach { code ->
            listOf(1L, 1_250L, 120_000L, 123_456_789L).forEach { units ->
                listOf('.', ',').forEach { separator ->
                    val money = Money(units, code)
                    assertEquals(money, Money.parse(money.toInput(separator), code, separator))
                }
            }
        }
    }
}
