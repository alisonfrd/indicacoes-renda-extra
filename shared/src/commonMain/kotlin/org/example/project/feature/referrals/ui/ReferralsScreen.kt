package org.example.project.feature.referrals.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_back
import indicacoes_kmp.shared.generated.resources.action_clear_filters
import indicacoes_kmp.shared.generated.resources.action_retry
import indicacoes_kmp.shared.generated.resources.app_title
import indicacoes_kmp.shared.generated.resources.sad_dino
import indicacoes_kmp.shared.generated.resources.state_empty_highlight
import indicacoes_kmp.shared.generated.resources.state_empty_title
import indicacoes_kmp.shared.generated.resources.state_error_title
import indicacoes_kmp.shared.generated.resources.state_image_description
import indicacoes_kmp.shared.generated.resources.state_no_results_highlight
import indicacoes_kmp.shared.generated.resources.state_no_results_title
import org.example.project.designsystem.ReferralsColors
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.PeriodFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.presentation.ReferralsUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralsScreen(
    state: ReferralsUiState,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectStatus: (ReferralStatus?) -> Unit,
    onClearFilters: () -> Unit,
    onToggleValuesHidden: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {},
    onBackClick: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_title)) },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.action_back),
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
                .fillMaxSize(),
        ) {
            when (state) {
                ReferralsUiState.Loading -> LoadingContent()
                ReferralsUiState.Error -> ErrorContent(onRetry = onRetry)
                ReferralsUiState.Empty -> EmptyContent()
                is ReferralsUiState.Content -> ContentBody(
                    content = state,
                    onSelectPeriod = onSelectPeriod,
                    onSelectStatus = onSelectStatus,
                    onClearFilters = onClearFilters,
                    onToggleValuesHidden = onToggleValuesHidden,
                    onItemClick = onItemClick,
                    onRefresh = onRefresh,
                )
            }
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Spacing.lg),
        ) {
            Text(stringResource(Res.string.state_error_title), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onRetry, modifier = Modifier.padding(top = Spacing.md)) {
                Text(stringResource(Res.string.action_retry))
            }
        }
    }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    val highlight = stringResource(Res.string.state_empty_highlight)
    IllustratedStateContent(
        message = stringResource(Res.string.state_empty_title, highlight)
            .withHighlight(highlight, ReferralsColors.periodActive),
        modifier = modifier,
    )
}

@Composable
private fun NoResultsContent(
    canClearFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val highlight = stringResource(Res.string.state_no_results_highlight)
    IllustratedStateContent(
        message = stringResource(Res.string.state_no_results_title, highlight)
            .withHighlight(highlight, ReferralsColors.periodActive),
        modifier = modifier,
        action = if (canClearFilters) {
            {
                TextButton(onClick = onClearFilters, modifier = Modifier.padding(top = Spacing.md)) {
                    Text(stringResource(Res.string.action_clear_filters))
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun IllustratedStateContent(
    message: AnnotatedString,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Spacing.lg),
        ) {
            Image(
                painter = painterResource(Res.drawable.sad_dino),
                contentDescription = stringResource(Res.string.state_image_description),
                modifier = Modifier.size(SadDinoSize),
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = message,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            action?.invoke()
        }
    }
}

private val SadDinoSize = 180.dp

/** Pinta [highlight] com [color] dentro da frase, preservando a ordem das palavras na tradução. */
private fun String.withHighlight(highlight: String, color: Color): AnnotatedString {
    val start = indexOf(highlight)
    return buildAnnotatedString {
        append(this@withHighlight)
        if (start >= 0) {
            addStyle(
                style = SpanStyle(color = color, fontWeight = FontWeight.Bold),
                start = start,
                end = start + highlight.length,
            )
        }
    }
}

@Composable
private fun ContentBody(
    content: ReferralsUiState.Content,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectStatus: (ReferralStatus?) -> Unit,
    onClearFilters: () -> Unit,
    onToggleValuesHidden: () -> Unit,
    onItemClick: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    var showPeriodSheet by remember { mutableStateOf(false) }
    var showStatusSheet by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        FilterChipsRow(
            filter = content.filter,
            onPeriodClick = { showPeriodSheet = true },
            onStatusClick = { showStatusSheet = true },
            valuesHidden = content.valuesHidden,
            onToggleValuesHidden = onToggleValuesHidden,
            onClearFilters = onClearFilters,
            modifier = Modifier.padding(vertical = Spacing.sm),
        )
        SummaryCard(
            summary = content.summary,
            valuesHidden = content.valuesHidden,
            modifier = Modifier.padding(
                start = Spacing.md,
                end = Spacing.md,
                top = Spacing.md,
                bottom = Spacing.xl,
            ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
            if (content.dayGroups.isEmpty()) {
                NoResultsContent(
                    canClearFilters = content.canClearFilters,
                    onClearFilters = onClearFilters,
                    modifier = Modifier.padding(top = Spacing.md),
                )
            } else {
                PullToRefreshBox(
                    isRefreshing = content.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(
                            top = Spacing.md,
                            bottom = Spacing.md,
                        ),
                    ) {
                        content.dayGroups.forEach { group ->
                            item(key = "header-${group.date}") {
                                DayHeader(date = group.date, today = content.today)
                            }
                            items(group.referrals, key = { it.id }) { referral ->
                                ReferralListItem(
                                    referral = referral,
                                    valuesHidden = content.valuesHidden,
                                    modifier = Modifier.padding(horizontal = Spacing.md),
                                    onClick = { onItemClick(referral.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPeriodSheet) {
        PeriodBottomSheet(
            selected = content.filter.period,
            onSelect = onSelectPeriod,
            onDismiss = { showPeriodSheet = false },
        )
    }
    if (showStatusSheet) {
        StatusBottomSheet(
            selected = content.filter.status,
            onSelect = onSelectStatus,
            onDismiss = { showStatusSheet = false },
        )
    }
}
