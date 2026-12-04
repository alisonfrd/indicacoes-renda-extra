package org.example.project.feature.referrals.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.example.project.designsystem.ReferralsColors
import org.example.project.designsystem.Spacing

/**
 * Linha selecionável usada nos bottom sheets de filtro. Cada opção é um cartão arredondado
 * próprio, para que a divisão entre itens fique visível como no restante da tela.
 */
@Composable
fun FilterOptionRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentContent: Color = ReferralsColors.periodActive,
    accentContainer: Color = ReferralsColors.validContainer,
) {
    val contentColor = if (selected) accentContent else MaterialTheme.colorScheme.onSurfaceVariant
    val containerColor = if (selected) accentContainer else MaterialTheme.colorScheme.surfaceVariant

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Spacing.sm),
        color = containerColor,
        border = if (selected) BorderStroke(1.dp, accentContent) else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(Spacing.md),
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = accentContent,
                )
            }
        }
    }
}
