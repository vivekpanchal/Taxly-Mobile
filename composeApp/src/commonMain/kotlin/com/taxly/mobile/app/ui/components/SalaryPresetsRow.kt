package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.Neutral400
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SalaryPresetsRow(
    currentSalary: String,
    onSelectPreset: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val presets = listOf(
        600_000L to "₹6L",
        1_200_000L to "₹12L",
        1_800_000L to "₹18L",
        2_500_000L to "₹25L",
        5_000_000L to "₹50L",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "QUICK PRESETS",
            style = MaterialTheme.typography.labelSmall,
            color = Neutral400,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            presets.forEach { (salary, label) ->
                val isSelected = currentSalary == salary.toString()
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPreset(TaxInputState.preset(salary)) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IndigoPrimary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun SalaryPresetsRowPreview() {
    TaxlyTheme {
        SalaryPresetsRow(
            currentSalary = "1800000",
            onSelectPreset = {},
        )
    }
}
