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
import com.taxly.mobile.tax.ResidenceCity
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RentAndResidenceCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text("Rent & Residence", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(Spacing.md))

        NumberInputField(
            label = "Annual Rent Paid",
            value = state.annualRentPaidInput,
            onValueChange = { onStateChange(state.copy(annualRentPaidInput = it)) },
        )
        Spacer(modifier = Modifier.height(Spacing.md))

        Text(
            "City of residence (for HRA metro exemption)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            ResidenceCity.entries.forEach { city ->
                FilterChip(
                    selected = state.residenceCity == city,
                    onClick = { onStateChange(state.copy(residenceCity = city)) },
                    label = { Text(city.name, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun RentAndResidenceCardPreview() {
    TaxlyTheme {
        RentAndResidenceCard(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
