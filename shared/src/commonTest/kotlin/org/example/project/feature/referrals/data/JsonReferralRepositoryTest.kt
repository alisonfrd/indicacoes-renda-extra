package org.example.project.feature.referrals.data

import kotlinx.coroutines.test.runTest
import org.example.project.feature.referrals.domain.Channel
import org.example.project.feature.referrals.domain.Money
import org.example.project.feature.referrals.domain.PaymentMethod
import org.example.project.feature.referrals.domain.ReferralLoadException
import org.example.project.feature.referrals.domain.ReferralStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant

class JsonReferralRepositoryTest {

    @Test
    fun `registro_valido_e_mapeado_para_o_dominio`() = runTest {
        val json = """
            [
              {
                "id": "ind_001",
                "name": "Gabrielle V",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        val referrals = JsonReferralRepository { json }.getReferrals()

        assertEquals(1, referrals.size)
        val referral = referrals.single()
        assertEquals("ind_001", referral.id)
        assertEquals("Gabrielle V", referral.name)
        assertEquals("T3 Ton Max", referral.product)
        assertEquals(Channel.REFERRAL_LINK, referral.channel)
        assertEquals(PaymentMethod.BOLETO, referral.paymentMethod)
        assertEquals(Money(31000), referral.amount)
        assertEquals(ReferralStatus.VALID, referral.status)
        assertEquals(Instant.parse("2026-03-12T14:42:10Z"), referral.createdAt)
    }

    @Test
    fun `enums_desconhecidos_viram_UNKNOWN`() = runTest {
        val json = """
            [
              {
                "id": "ind_x",
                "name": "Fulano",
                "product": "T3 Ton Max",
                "channel": "NOVO_CANAL",
                "paymentMethod": "PIX",
                "amount": 100.0,
                "status": "AGUARDANDO",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        val referral = JsonReferralRepository { json }.getReferrals().single()

        assertEquals(Channel.UNKNOWN, referral.channel)
        assertEquals(PaymentMethod.UNKNOWN, referral.paymentMethod)
        assertEquals(ReferralStatus.UNKNOWN, referral.status)
    }

    @Test
    fun `campo_obrigatorio_ausente_falha_com_erro_de_dominio`() = runTest {
        val json = """
            [
              {
                "id": "ind_x",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 100.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        assertFailsWith<ReferralLoadException> {
            JsonReferralRepository { json }.getReferrals()
        }
    }

    @Test
    fun `data_invalida_falha_com_erro_de_dominio`() = runTest {
        val json = """
            [
              {
                "id": "ind_x",
                "name": "Fulano",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 100.0,
                "status": "VALID",
                "createdAt": "nao-e-uma-data"
              }
            ]
        """.trimIndent()

        assertFailsWith<ReferralLoadException> {
            JsonReferralRepository { json }.getReferrals()
        }
    }

    @Test
    fun `json_malformado_falha_com_erro_de_dominio`() = runTest {
        assertFailsWith<ReferralLoadException> {
            JsonReferralRepository { "{ nao fecha" }.getReferrals()
        }
    }

    @Test
    fun `array_vazio_retorna_lista_vazia_sem_erro`() = runTest {
        val referrals = JsonReferralRepository { "[]" }.getReferrals()

        assertTrue(referrals.isEmpty())
    }

    @Test
    fun `amount_310_ponto_0_vira_31000_centavos`() = runTest {
        val json = """
            [
              {
                "id": "ind_x",
                "name": "Fulano",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        val referral = JsonReferralRepository { json }.getReferrals().single()

        assertEquals(Money(31000), referral.amount)
    }
}
