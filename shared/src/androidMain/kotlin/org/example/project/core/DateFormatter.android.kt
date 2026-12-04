package org.example.project.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import java.time.format.DateTimeFormatter
import java.util.Locale

actual fun createDateFormatter(): DateFormatter = object : DateFormatter {
    private val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("pt-BR"))

    override fun formatFullDate(date: LocalDate): String {
        val javaDate = java.time.LocalDate.of(date.year, date.month.number, date.day)
        return formatter.format(javaDate)
    }
}
