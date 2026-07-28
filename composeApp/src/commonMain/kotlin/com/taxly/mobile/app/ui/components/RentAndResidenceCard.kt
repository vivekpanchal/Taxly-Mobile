package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.TaxInputState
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
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("🏠 Rent & Residence", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            NumberInputField(
                label = "Annual Rent Paid",
                value = state.annualRentPaidInput,
                onValueChange = { onStateChange(state.copy(annualRentPaidInput = it)) },
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text("City of Residence (for HRA Metro exemption):", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ResidenceCity.entries.forEach { city ->
                    FilterChip(
                        selected = state.residenceCity == city,
                        onClick = { onStateChange(state.copy(residenceCity = city)) },
                        label = { Text(city.name, fontSize = 12.sp) },
                    )
                }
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
