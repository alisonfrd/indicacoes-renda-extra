package org.example.project.core

import kotlinx.datetime.LocalDate

interface DateFormatter {
    fun formatFullDate(date: LocalDate): String
}

expect fun createDateFormatter(): DateFormatter
