package com.taxly.mobile.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.formatInr
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.AnnualTaxProfile
import com.taxly.mobile.tax.Fy2026_27Rules
import com.taxly.mobile.tax.RegimeTaxResult
import com.taxly.mobile.tax.SalaryIncome
import com.taxly.mobile.tax.TaxCalculator
import com.taxly.mobile.tax.TaxRegime
import com.taxly.mobile.tax.TaxVerdict
import com.taxly.mobile.tax.UnsupportedIncomeSource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun VerdictSummaryCard(
    verdict: TaxVerdict,
    modifier: Modifier = Modifier,
) {
    var showBreakdown by remember { mutableStateOf(false) }
    val isSame = verdict.annualSavings == 0L

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Recommendation Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (isSame) Color(0xFFE9ECEF) else Color(0xFFE6F4EA),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (isSame) "Both Regimes Equal" else "${verdict.recommendedRegime.name} REGIME IS RECOMMENDED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSame) Color.DarkGray else Color(0xFF137333),
                        )
                        if (!isSame) {
                            Text(
                                text = "Save ${formatInr(verdict.annualSavings)} / year",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF137333),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Side-by-side Regime Comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                RegimeColumn(
                    title = "Old Regime",
                    result = verdict.oldRegime,
                    isRecommended = verdict.recommendedRegime == TaxRegime.OLD,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                RegimeColumn(
                    title = "New Regime",
                    result = verdict.newRegime,
                    isRecommended = verdict.recommendedRegime == TaxRegime.NEW,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { showBreakdown = !showBreakdown },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(if (showBreakdown) "Hide Tax Breakdown ▲" else "View Detailed Tax Breakdown ▼")
            }

            AnimatedVisibility(
                visible = showBreakdown,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Detailed Tax Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BreakdownRow("Taxable Income", verdict.oldRegime.taxableIncome, verdict.newRegime.taxableIncome)
                    BreakdownRow("Standard Deduction", verdict.oldRegime.appliedDeductions.standardDeduction, verdict.newRegime.appliedDeductions.standardDeduction)
                    BreakdownRow("HRA Exemption", verdict.oldRegime.appliedDeductions.hraExemption, 0)
                    BreakdownRow("Sec 80C (EPF + Inv)", verdict.oldRegime.appliedDeductions.section80C, 0)
                    BreakdownRow("Sec 80D (Health)", verdict.oldRegime.appliedDeductions.section80D, 0)
                    BreakdownRow("Sec 80CCD(1B) NPS", verdict.oldRegime.appliedDeductions.section80Ccd1B, 0)
                    BreakdownRow("Home Loan Interest", verdict.oldRegime.appliedDeductions.selfOccupiedHomeLoanInterest, 0)
                    BreakdownRow("Savings Interest", verdict.oldRegime.appliedDeductions.savingsInterest, 0)
                    BreakdownRow("Tax Before Cess", verdict.oldRegime.taxBeforeCess, verdict.newRegime.taxBeforeCess)
                    BreakdownRow("Sec 87A Rebate", verdict.oldRegime.rebate, verdict.newRegime.rebate)
                    BreakdownRow("Surcharge", verdict.oldRegime.surcharge, verdict.newRegime.surcharge)
                    BreakdownRow("Cess (4%)", verdict.oldRegime.cess, verdict.newRegime.cess)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    BreakdownRow("Total Tax Payable", verdict.oldRegime.taxPayable, verdict.newRegime.taxPayable, isBold = true)
                }
            }
        }
    }
}

@Composable
fun RegimeColumn(
    title: String,
    result: RegimeTaxResult,
    isRecommended: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isRecommended) Color(0xFFF1F8E9) else Color(0xFFF8F9FA),
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatInr(result.taxPayable),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (isRecommended) Color(0xFF2E7D32) else Color.Unspecified,
            )
            Text(
                text = "Tax Payable",
                fontSize = 11.sp,
                color = Color.Gray,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Taxable: ${formatInr(result.taxableIncome)}",
                fontSize = 12.sp,
                color = Color.DarkGray,
            )
        }
    }
}

@Composable
fun UnsupportedIncomeCard(
    sources: Set<UnsupportedIncomeSource>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "⚠️ Specialised Calculation Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF856404),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Taxly is optimized for Salaried taxpayers in FY 2026-27. Selected sources (${sources.joinToString { it.name }}) require custom tax schedules.",
                fontSize = 13.sp,
                color = Color(0xFF856404),
            )
        }
    }
}

@Preview
@Composable
private fun VerdictSummaryCardPreview() {
    val sampleVerdict = TaxCalculator(Fy2026_27Rules).calculate(
        AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1800000,
                basicSalary = 900000,
                houseRentAllowance = 360000,
                employeeProvidentFund = 108000,
            ),
        ),
    )
    TaxlyTheme {
        VerdictSummaryCard(verdict = sampleVerdict)
    }
}

@Preview
@Composable
private fun UnsupportedIncomeCardPreview() {
    TaxlyTheme {
        UnsupportedIncomeCard(sources = setOf(UnsupportedIncomeSource.CAPITAL_GAINS, UnsupportedIncomeSource.CRYPTO_ASSETS))
    }
}
