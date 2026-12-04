package org.example.project.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

actual fun createDateFormatter(): DateFormatter = object : DateFormatter {
    private val ptBrLocale = NSLocale(localeIdentifier = "pt_BR")
    private val dateFormatter = NSDateFormatter().apply {
        locale = ptBrLocale
        dateFormat = "d MMMM yyyy"
    }
    private val dateTimeFormatter = NSDateFormatter().apply {
        locale = ptBrLocale
        dateFormat = "d MMMM yyyy, HH:mm"
    }
    private val calendar = NSCalendar.currentCalendar

    override fun formatFullDate(date: LocalDate): String {
        val nsDate = dateFrom(date.year, date.month.number, date.day)
            ?: return "${date.day}/${date.month.number}/${date.year}"
        return dateFormatter.stringFromDate(nsDate)
    }

    override fun formatDateAndTime(dateTime: LocalDateTime): String {
        val nsDate = dateFrom(dateTime.year, dateTime.month.number, dateTime.day, dateTime.hour, dateTime.minute)
            ?: return "${dateTime.day}/${dateTime.month.number}/${dateTime.year} ${dateTime.hour}:${dateTime.minute}"
        return dateTimeFormatter.stringFromDate(nsDate)
    }

    private fun dateFrom(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): NSDate? {
        val components = NSDateComponents().apply {
            this.year = year.toLong()
            this.month = month.toLong()
            this.day = day.toLong()
            this.hour = hour.toLong()
            this.minute = minute.toLong()
        }
        return calendar.dateFromComponents(components)
    }
}
