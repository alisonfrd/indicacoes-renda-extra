package org.example.project.core

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

actual fun createMoneyFormatter(): MoneyFormatter = object : MoneyFormatter {
    private val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        locale = NSLocale(localeIdentifier = "pt_BR")
    }

    override fun format(cents: Long): String {
        // NSNumberFormatter só aceita NSNumber; a conversão para Double acontece só
        // nesta borda de formatação nativa, nunca no cálculo/armazenamento do valor.
        val reais = cents.toDouble() / 100.0
        return formatter.stringFromNumber(NSNumber(reais)) ?: "R$ $reais"
    }
}
