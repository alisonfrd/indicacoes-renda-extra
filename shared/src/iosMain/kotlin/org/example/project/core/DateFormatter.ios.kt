package org.example.project.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

actual fun createDateFormatter(): DateFormatter = object : DateFormatter {
    private val formatter = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = "pt_BR")
        dateFormat = "d MMMM yyyy"
    }
    private val calendar = NSCalendar.currentCalendar

    override fun formatFullDate(date: LocalDate): String {
        val components = NSDateComponents().apply {
            year = date.year.toLong()
            month = date.month.number.toLong()
            day = date.day.toLong()
        }
        val nsDate = calendar.dateFromComponents(components)
            ?: return "${date.day}/${date.month.number}/${date.year}"
        return formatter.stringFromDate(nsDate)
    }
}
