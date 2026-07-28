package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.TaxInputState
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
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("👨‍👩‍👧 Taxpayer & Family Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Text("Taxpayer Age Group:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AgeGroup.entries.forEach { age ->
                    val label = when (age) {
                        AgeGroup.BELOW_60 -> "< 60 Yrs"
                        AgeGroup.FROM_60_TO_79 -> "60-79 Yrs (Senior)"
                        AgeGroup.OVER_80 -> "80+ Yrs (Super Senior)"
                    }
                    FilterChip(
                        selected = state.taxpayerAgeGroup == age,
                        onClick = { onStateChange(state.copy(taxpayerAgeGroup = age)) },
                        label = { Text(label, fontSize = 12.sp) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Parents are Senior Citizens (60+ yrs)", fontSize = 13.sp)
                Switch(
                    checked = state.parentsAreSeniorCitizens,
                    onCheckedChange = { onStateChange(state.copy(parentsAreSeniorCitizens = it)) },
                )
            }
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
