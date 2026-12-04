package org.example.project.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import java.time.format.DateTimeFormatter
import java.util.Locale

actual fun createDateFormatter(): DateFormatter = object : DateFormatter {
    private val locale = Locale.forLanguageTag("pt-BR")
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", locale)

    override fun formatFullDate(date: LocalDate): String {
        val javaDate = java.time.LocalDate.of(date.year, date.month.number, date.day)
        return dateFormatter.format(javaDate)
    }

    override fun formatDateAndTime(dateTime: LocalDateTime): String {
        val javaDateTime = java.time.LocalDateTime.of(
            dateTime.year,
            dateTime.month.number,
            dateTime.day,
            dateTime.hour,
            dateTime.minute,
        )
        return dateTimeFormatter.format(javaDateTime)
    }
}
