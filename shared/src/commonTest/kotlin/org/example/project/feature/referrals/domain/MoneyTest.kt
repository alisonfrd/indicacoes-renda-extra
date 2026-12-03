package org.example.project.feature.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyTest {

    @Test
    fun `plus soma centavos`() {
        assertEquals(Money(500), Money(200) + Money(300))
    }

    @Test
    fun `sum de lista vazia e Money ZERO`() {
        assertEquals(Money.ZERO, emptyList<Money>().sum())
    }

    @Test
    fun `sum soma todos os valores da lista`() {
        val total = listOf(Money(100), Money(200), Money(300)).sum()
        assertEquals(Money(600), total)
    }
}
