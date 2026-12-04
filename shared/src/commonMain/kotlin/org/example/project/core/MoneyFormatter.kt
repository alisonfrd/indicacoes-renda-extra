package org.example.project.core

interface MoneyFormatter {
    fun format(cents: Long): String
}

expect fun createMoneyFormatter(): MoneyFormatter
