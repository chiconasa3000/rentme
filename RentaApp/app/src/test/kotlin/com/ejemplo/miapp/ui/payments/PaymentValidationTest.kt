package com.ejemplo.miapp.ui.payments

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class PaymentValidationTest {
    @Test
    fun `amounts respect database precision and positivity`() {
        assertTrue(validMoney(BigDecimal("99999999.99"), false))
        assertFalse(validMoney(BigDecimal("100000000.00"), false))
        assertFalse(validMoney(BigDecimal("0"), false))
        assertTrue(validMoney(BigDecimal("0.00"), true))
        assertFalse(validMoney(BigDecimal("-1"), true))
        assertFalse(validMoney(BigDecimal("1.234"), true))
        assertFalse(validMoney(null, true))
    }

    @Test
    fun `dates require valid values and exact formats`() {
        val date = Regex("\\d{4}-\\d{2}-\\d{2}")
        val month = Regex("\\d{4}-\\d{2}")
        assertTrue(validDate("2024-02-29", "yyyy-MM-dd", date))
        assertFalse(validDate("2025-02-29", "yyyy-MM-dd", date))
        assertFalse(validDate("2025-2-01", "yyyy-MM-dd", date))
        assertTrue(validDate("2025-12", "yyyy-MM", month))
        assertFalse(validDate("2025-13", "yyyy-MM", month))
    }
}
