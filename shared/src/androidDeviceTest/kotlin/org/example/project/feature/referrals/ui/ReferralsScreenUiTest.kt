package org.example.project.feature.referrals.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Instant

@RunWith(AndroidJUnit4::class)
class ReferralsScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val today = LocalDate(2026, 3, 12)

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

    private fun setScreen(
        state: ReferralsUiState,
        onClearFilters: () -> Unit = {},
        onRetry: () -> Unit = {},
        onRefresh: () -> Unit = {},
    ) {
        composeRule.setContent {
            ReferralsTheme {
                ReferralsScreen(
                    state = state,
                    onSelectPeriod = {},
                    onSelectStatus = {},
                    onClearFilters = onClearFilters,
                    onToggleValuesHidden = {},
                    onRetry = onRetry,
                    onItemClick = {},
                    onRefresh = onRefresh,
                )
            }
        }
    }

    @Test
    fun conteudoMostraItensDaLista() {
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(),
            summary = ReferralSummary(ReferralStatus.VALID, count = 1, total = Money(31000)),
            dayGroups = listOf(
                ReferralDayGroup(
                    date = today,
                    referrals = listOf(referral("1", "Gabrielle V", ReferralStatus.VALID)),
                ),
            ),
            valuesHidden = false,
            canClearFilters = false,
            today = today,
        )

        setScreen(state)

        composeRule.onNodeWithText("Gabrielle V").assertIsDisplayed()
    }

    @Test
    fun semResultadoMostraLimparFiltrosEAciona() {
        var cleared = false
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(status = ReferralStatus.INVALID),
            summary = ReferralSummary(ReferralStatus.INVALID, count = 0, total = Money.ZERO),
            dayGroups = emptyList(),
            valuesHidden = false,
            canClearFilters = true,
            today = today,
        )

        setScreen(state, onClearFilters = { cleared = true })

        composeRule.onNodeWithText("Limpar filtros").performClick()
        assert(cleared)
    }

    @Test
    fun puxarAListaParaBaixoPedeAtualizacao() {
        var refreshed = false
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(),
            summary = ReferralSummary(ReferralStatus.VALID, count = 1, total = Money(31000)),
            dayGroups = listOf(
                ReferralDayGroup(
                    date = today,
                    referrals = listOf(referral("1", "Gabrielle V", ReferralStatus.VALID)),
                ),
            ),
            valuesHidden = false,
            canClearFilters = false,
            today = today,
        )

        setScreen(state, onRefresh = { refreshed = true })

        // Arrasto lento e em vários passos: o nested scroll do PullToRefreshBox precisa acumular
        // deslocamento para cruzar o limiar, o que um swipeDown() curto não faz.
        composeRule.onNodeWithText("Gabrielle V").performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, 60f)) }
            up()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) { refreshed }
    }

    @Test
    fun vazioMostraIlustracaoEMensagem() {
        setScreen(ReferralsUiState.Empty)

        composeRule.onNodeWithContentDescription("Dinossauro triste").assertIsDisplayed()
        composeRule.onNodeWithText("Você ainda não tem indicações.").assertIsDisplayed()
    }

    @Test
    fun semResultadoMostraIlustracaoEMensagem() {
        val state = ReferralsUiState.Content(
            filter = ReferralFilter(status = ReferralStatus.INVALID),
            summary = ReferralSummary(ReferralStatus.INVALID, count = 0, total = Money.ZERO),
            dayGroups = emptyList(),
            valuesHidden = false,
            canClearFilters = true,
            today = today,
        )

        setScreen(state)

        composeRule.onNodeWithContentDescription("Dinossauro triste").assertIsDisplayed()
        composeRule.onNodeWithText("Nenhuma indicação encontrada para esse filtro.").assertIsDisplayed()
    }

    @Test
    fun erroMostraTentarNovamenteEAciona() {
        var retried = false

        setScreen(ReferralsUiState.Error, onRetry = { retried = true })

        composeRule.onNodeWithText("Tentar novamente").performClick()
        assert(retried)
    }
}
