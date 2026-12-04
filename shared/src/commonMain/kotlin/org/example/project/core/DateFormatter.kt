package org.example.project.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

interface DateFormatter {
    fun formatFullDate(date: LocalDate): String
    fun formatDateAndTime(dateTime: LocalDateTime): String
}

expect fun createDateFormatter(): DateFormatter
