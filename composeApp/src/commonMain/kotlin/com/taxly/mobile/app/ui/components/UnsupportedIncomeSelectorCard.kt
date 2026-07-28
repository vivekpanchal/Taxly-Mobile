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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.TaxInputState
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
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("⚡ Additional Income Sources", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Select if you have non-salary income to check eligibility:", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        label = { Text(source.name, fontSize = 11.sp) },
                    )
                }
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
