package org.example.project.feature.referrals.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlinx.datetime.LocalDate
import org.example.project.designsystem.ReferralsTheme
import org.example.project.feature.referrals.domain.Channel
import org.example.project.feature.referrals.domain.Money
import org.example.project.feature.referrals.domain.PaymentMethod
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralDayGroup
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.domain.ReferralSummary
import org.example.project.feature.referrals.presentation.ReferralsUiState
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Instant

private val Today = LocalDate(2026, 3, 12)

private fun referral(id: String, name: String, status: ReferralStatus): Referral = Referral(
    id = id,
    name = name,
    product = "T3 Ton Max",
    channel = Channel.REFERRAL_LINK,
    paymentMethod = PaymentMethod.BOLETO,
    amount = Money(31000),
    status = status,
    createdAt = Instant.parse("2026-03-12T14:42:10Z"),
)

@OptIn(ExperimentalTestApi::class)
class ReferralsScreenUiTest {

    @Test
    fun conteudoMostraItensDaLista() = runComposeUiTest {
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(),
            summary = ReferralSummary(ReferralStatus.VALID, count = 1, total = Money(31000)),
            dayGroups = listOf(
                ReferralDayGroup(date = Today, referrals = listOf(referral("1", "Gabrielle V", ReferralStatus.VALID))),
            ),
            valuesHidden = false,
            canClearFilters = false,
            today = Today,
        )

        setContent {
            ReferralsTheme {
                ReferralsScreen(
                    state = state,
                    onSelectPeriod = {},
                    onSelectStatus = {},
                    onClearFilters = {},
                    onToggleValuesHidden = {},
                    onRetry = {},
                    onItemClick = {},
                )
            }
        }

        onNodeWithText("Gabrielle V").assertIsDisplayed()
    }

    @Test
    fun semResultadoMostraLimparFiltrosEAciona() = runComposeUiTest {
        var cleared = false
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(status = ReferralStatus.INVALID),
            summary = ReferralSummary(ReferralStatus.INVALID, count = 0, total = Money.ZERO),
            dayGroups = emptyList(),
            valuesHidden = false,
            canClearFilters = true,
            today = Today,
        )

        setContent {
            ReferralsTheme {
                ReferralsScreen(
                    state = state,
                    onSelectPeriod = {},
                    onSelectStatus = {},
                    onClearFilters = { cleared = true },
                    onToggleValuesHidden = {},
                    onRetry = {},
                    onItemClick = {},
                )
            }
        }

        onNodeWithText("Limpar filtros").performClick()
        assertTrue(cleared)
    }

    @Test
    fun erroMostraTentarNovamenteEAciona() = runComposeUiTest {
        var retried = false

        setContent {
            ReferralsTheme {
                ReferralsScreen(
                    state = ReferralsUiState.Error,
                    onSelectPeriod = {},
                    onSelectStatus = {},
                    onClearFilters = {},
                    onToggleValuesHidden = {},
                    onRetry = { retried = true },
                    onItemClick = {},
                )
            }
        }

        onNodeWithText("Tentar novamente").performClick()
        assertTrue(retried)
    }
}
