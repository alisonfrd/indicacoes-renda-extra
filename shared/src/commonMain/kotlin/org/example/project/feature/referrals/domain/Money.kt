package org.example.project.feature.referrals.domain

data class Money(val cents: Long) {

    operator fun plus(other: Money): Money = Money(cents + other.cents)

    companion object {
        val ZERO = Money(0)
    }
}

fun Iterable<Money>.sum(): Money = fold(Money.ZERO) { acc, money -> acc + money }
