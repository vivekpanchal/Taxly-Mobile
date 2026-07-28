package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.FormTab
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.IndigoPrimary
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Tab Row Header
            TabRow(
                selectedTabIndex = state.activeTab.ordinal,
                containerColor = Color.Transparent,
                contentColor = IndigoPrimary,
                indicator = { tabPositions ->
                    if (state.activeTab.ordinal < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.activeTab.ordinal]),
                            height = 3.dp,
                            color = IndigoPrimary,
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
                                text = "${tab.icon} ${tab.title}",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) IndigoPrimary else Color.Gray,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tab Body Content
            when (state.activeTab) {
                FormTab.SALARY -> IncomeDetailsCard(state = state, onStateChange = onStateChange)
                FormTab.RENT -> RentAndResidenceCard(state = state, onStateChange = onStateChange)
                FormTab.DEDUCTIONS -> DeductionsCard(state = state, onStateChange = onStateChange)
                FormTab.PROFILE -> {
                    Column {
                        AgeAndFamilyCard(state = state, onStateChange = onStateChange)
                        Spacer(modifier = Modifier.height(12.dp))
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
