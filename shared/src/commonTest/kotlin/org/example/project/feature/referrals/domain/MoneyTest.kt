package org.example.project.feature.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyTest {

    @Test
    fun `plus_soma_centavos`() {
        assertEquals(Money(500), Money(200) + Money(300))
    }

    @Test
    fun `sum_de_lista_vazia_e_Money_ZERO`() {
        assertEquals(Money.ZERO, emptyList<Money>().sum())
    }

    @Test
    fun `sum_soma_todos_os_valores_da_lista`() {
        val total = listOf(Money(100), Money(200), Money(300)).sum()
        assertEquals(Money(600), total)
    }
}
