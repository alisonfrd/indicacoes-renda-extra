package org.example.project.feature.referrals.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_back
import indicacoes_kmp.shared.generated.resources.action_hide_values
import indicacoes_kmp.shared.generated.resources.action_show_values
import indicacoes_kmp.shared.generated.resources.detail_label_amount
import indicacoes_kmp.shared.generated.resources.detail_label_channel
import indicacoes_kmp.shared.generated.resources.detail_label_created_at
import indicacoes_kmp.shared.generated.resources.detail_label_payment_method
import indicacoes_kmp.shared.generated.resources.detail_label_product
import indicacoes_kmp.shared.generated.resources.detail_not_found_title
import indicacoes_kmp.shared.generated.resources.detail_title
import indicacoes_kmp.shared.generated.resources.hidden_value_announcement
import indicacoes_kmp.shared.generated.resources.hidden_value_mask
import kotlinx.datetime.LocalDateTime
import org.example.project.designsystem.AppCard
import org.example.project.designsystem.Badge
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.Referral
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralDetailScreen(
    referral: Referral?,
    createdAtLocal: LocalDateTime?,
    valuesHidden: Boolean,
    onToggleValuesHidden: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
                actions = {
                    if (referral != null) {
                        IconButton(onClick = onToggleValuesHidden, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = if (valuesHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(
                                    if (valuesHidden) Res.string.action_show_values else Res.string.action_hide_values,
                                ),
                            )
                        }
                    }
                },
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
            if (referral == null) {
                Text(
                    text = stringResource(Res.string.detail_not_found_title),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Spacing.lg),
                )
            } else {
                ReferralDetailContent(
                    referral = referral,
                    createdAtLocal = createdAtLocal,
                    valuesHidden = valuesHidden,
                )
            }
        }
    }
}

@Composable
private fun ReferralDetailContent(
    referral: Referral,
    createdAtLocal: LocalDateTime?,
    valuesHidden: Boolean,
) {
    val moneyFormatter = rememberMoneyFormatter()
    val dateFormatter = rememberDateFormatter()
    val amountText = if (valuesHidden) {
        stringResource(Res.string.hidden_value_mask)
    } else {
        moneyFormatter.format(referral.amount.cents)
    }
    val statusColors = referral.status.colors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        AppCard {
            Column(Modifier.padding(Spacing.md)) {
                Text(referral.name, style = MaterialTheme.typography.headlineSmall)
                Badge(
                    text = referral.status.label(),
                    containerColor = statusColors.container,
                    contentColor = statusColors.content,
                    modifier = Modifier.padding(top = Spacing.sm),
                )
                Text(
                    text = referral.status.phrase(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = Spacing.sm),
                )
            }
        }

        val fields = buildList {
            add(DetailFieldData(stringResource(Res.string.detail_label_product), referral.product))
            add(DetailFieldData(stringResource(Res.string.detail_label_channel), referral.channel.label()))
            add(DetailFieldData(stringResource(Res.string.detail_label_payment_method), referral.paymentMethod.label()))
            add(
                DetailFieldData(
                    label = stringResource(Res.string.detail_label_amount),
                    value = amountText,
                    accessibilityValue = if (valuesHidden) stringResource(Res.string.hidden_value_announcement) else null,
                ),
            )
            if (createdAtLocal != null) {
                add(
                    DetailFieldData(
                        stringResource(Res.string.detail_label_created_at),
                        dateFormatter.formatDateAndTime(createdAtLocal),
                    ),
                )
            }
        }

        AppCard {
            Column(Modifier.fillMaxWidth()) {
                fields.forEachIndexed { index, field ->
                    DetailFieldRow(field)
                    if (index != fields.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
            }
        }
    }
}

private data class DetailFieldData(
    val label: String,
    val value: String,
    val accessibilityValue: String? = null,
)

@Composable
private fun DetailFieldRow(field: DetailFieldData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = field.value,
            style = MaterialTheme.typography.bodyLarge,
            modifier = if (field.accessibilityValue != null) {
                Modifier.semantics { contentDescription = field.accessibilityValue }
            } else {
                Modifier
            },
        )
    }
}
