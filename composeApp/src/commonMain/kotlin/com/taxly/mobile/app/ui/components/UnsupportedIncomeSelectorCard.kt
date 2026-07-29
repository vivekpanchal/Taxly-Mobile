package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.UnsupportedIncomeSource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnsupportedIncomeSelectorCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text("Additional Income Sources", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            "Select if you have non-salary income to check eligibility",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            UnsupportedIncomeSource.entries.forEach { source ->
                val isSelected = state.selectedUnsupportedSources.contains(source)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val newSet = if (isSelected) {
                            state.selectedUnsupportedSources - source
                        } else {
                            state.selectedUnsupportedSources + source
                        }
                        onStateChange(state.copy(selectedUnsupportedSources = newSet))
                    },
                    label = { Text(source.name, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun UnsupportedIncomeSelectorCardPreview() {
    TaxlyTheme {
        UnsupportedIncomeSelectorCard(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
