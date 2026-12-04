package org.example.project.core

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

actual fun createMoneyFormatter(): MoneyFormatter = object : MoneyFormatter {
    private val numberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    override fun format(cents: Long): String =
        numberFormat.format(BigDecimal.valueOf(cents, 2))
}
