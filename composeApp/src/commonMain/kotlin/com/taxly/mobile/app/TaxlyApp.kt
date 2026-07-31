package com.taxly.mobile.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.ui.components.DeductionOptimizationCard
import com.taxly.mobile.app.ui.components.HeroVerdictCard
import com.taxly.mobile.app.ui.components.SalaryPresetsRow
import com.taxly.mobile.app.ui.components.TabbedFormSection
import com.taxly.mobile.app.ui.components.UnsupportedIncomeCard
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.Neutral400
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.Fy2026_27Rules
import com.taxly.mobile.tax.TaxCalculationOutcome
import com.taxly.mobile.tax.TaxCalculator
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun TaxlyApp(
    modifier: Modifier = Modifier,
) {
    var state by remember { mutableStateOf(TaxInputState()) }
    val calculator = remember { TaxCalculator(Fy2026_27Rules) }
    val outcome = remember(state) { calculator.evaluate(state.toAnnualTaxProfile()) }

    TaxlyTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Taxly",
                                style = MaterialTheme.typography.headlineLarge,
                                color = IndigoPrimary,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "FY 2026-27",
                                style = MaterialTheme.typography.labelSmall,
                                color = Neutral400,
                            )
                        }
                        Text(
                            text = "Smart & offline salary tax planner",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                when (outcome) {
                    is TaxCalculationOutcome.Calculated -> HeroVerdictCard(verdict = outcome.verdict)
                    is TaxCalculationOutcome.UnsupportedIncome -> UnsupportedIncomeCard(sources = outcome.sources)
                }

                SalaryPresetsRow(
                    currentSalary = state.taxableSalaryInput,
                    onSelectPreset = { presetState -> state = presetState },
                )

                DeductionOptimizationCard(state = state)

                TabbedFormSection(
                    state = state,
                    onStateChange = { newState -> state = newState },
                )

                Spacer(modifier = Modifier.height(Spacing.xl))
            }
        }
    }
}

@Preview
@Composable
private fun TaxlyAppPreview() {
    TaxlyApp()
}
