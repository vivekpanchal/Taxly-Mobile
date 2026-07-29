package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.AgeGroup
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgeAndFamilyCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text("Taxpayer & Family Profile", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(Spacing.md))

        Text(
            "Taxpayer age group",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AgeGroup.entries.forEach { age ->
                val label = when (age) {
                    AgeGroup.BELOW_60 -> "< 60 Yrs"
                    AgeGroup.FROM_60_TO_79 -> "60-79 Yrs (Senior)"
                    AgeGroup.OVER_80 -> "80+ Yrs (Super Senior)"
                }
                FilterChip(
                    selected = state.taxpayerAgeGroup == age,
                    onClick = { onStateChange(state.copy(taxpayerAgeGroup = age)) },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Parents are senior citizens (60+ yrs)", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = state.parentsAreSeniorCitizens,
                onCheckedChange = { onStateChange(state.copy(parentsAreSeniorCitizens = it)) },
                colors = SwitchDefaults.colors(checkedTrackColor = IndigoPrimary),
            )
        }
    }
}

@Preview
@Composable
private fun AgeAndFamilyCardPreview() {
    TaxlyTheme {
        AgeAndFamilyCard(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
