package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.FormTab
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.CardCorner
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun TabbedFormSection(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CardCorner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            TabRow(
                selectedTabIndex = state.activeTab.ordinal,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (state.activeTab.ordinal < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.activeTab.ordinal]),
                            height = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                divider = {},
            ) {
                FormTab.entries.forEach { tab ->
                    val isSelected = state.activeTab == tab
                    Tab(
                        selected = isSelected,
                        onClick = { onStateChange(state.copy(activeTab = tab)) },
                        text = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            when (state.activeTab) {
                FormTab.SALARY -> IncomeDetailsCard(state = state, onStateChange = onStateChange)
                FormTab.RENT -> RentAndResidenceCard(state = state, onStateChange = onStateChange)
                FormTab.DEDUCTIONS -> DeductionsCard(state = state, onStateChange = onStateChange)
                FormTab.PROFILE -> {
                    Column {
                        AgeAndFamilyCard(state = state, onStateChange = onStateChange)
                        Spacer(modifier = Modifier.height(Spacing.md))
                        UnsupportedIncomeSelectorCard(state = state, onStateChange = onStateChange)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun TabbedFormSectionPreview() {
    TaxlyTheme {
        TabbedFormSection(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
