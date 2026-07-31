package com.taxly.mobile.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.formatInr
import com.taxly.mobile.app.ui.theme.CardCorner
import com.taxly.mobile.app.ui.theme.EmeraldSavings
import com.taxly.mobile.app.ui.theme.IndigoDark
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.Neutral200
import com.taxly.mobile.app.ui.theme.Neutral400
import com.taxly.mobile.app.ui.theme.Neutral600
import com.taxly.mobile.app.ui.theme.RoseOldRegime
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.AnnualTaxProfile
import com.taxly.mobile.tax.Fy2026_27Rules
import com.taxly.mobile.tax.SalaryIncome
import com.taxly.mobile.tax.TaxCalculator
import com.taxly.mobile.tax.TaxRegime
import com.taxly.mobile.tax.TaxVerdict
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun HeroVerdictCard(
    verdict: TaxVerdict,
    modifier: Modifier = Modifier,
) {
    var showBreakdown by remember { mutableStateOf(false) }
    val isSame = verdict.annualSavings == 0L

    val maxTax = maxOf(verdict.oldRegime.taxPayable, verdict.newRegime.taxPayable, 1L).toFloat()
    val oldTaxRatio = (verdict.oldRegime.taxPayable / maxTax).coerceIn(0.05f, 1.0f)
    val newTaxRatio = (verdict.newRegime.taxPayable / maxTax).coerceIn(0.05f, 1.0f)

    val animatedOldRatio by animateFloatAsState(targetValue = oldTaxRatio, animationSpec = tween(600))
    val animatedNewRatio by animateFloatAsState(targetValue = newTaxRatio, animationSpec = tween(600))

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CardCorner),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CardCorner - 4.dp))
                    .background(
                        brush = if (isSame) {
                            Brush.horizontalGradient(listOf(Neutral600, Color(0xFF334155)))
                        } else {
                            Brush.horizontalGradient(listOf(IndigoPrimary, IndigoDark))
                        },
                    )
                    .padding(Spacing.lg),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isSame) "BOTH REGIMES ARE EQUAL" else "RECOMMENDED REGIME",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f),
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        ) {
                            Text(
                                text = verdict.recommendedRegime.name + " REGIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.sm))

                    if (!isSame) {
                        Text(
                            text = "Save ${formatInr(verdict.annualSavings)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = "per year by switching to ${verdict.recommendedRegime.name} Regime",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    } else {
                        Text(
                            text = "Tax Payable: ${formatInr(verdict.newRegime.taxPayable)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            Text(
                text = "REGIME COMPARISON",
                style = MaterialTheme.typography.labelSmall,
                color = Neutral400,
            )
            Spacer(modifier = Modifier.height(Spacing.md))

            RegimeBarRow(
                label = "Old Regime",
                amount = verdict.oldRegime.taxPayable,
                ratio = animatedOldRatio,
                barColor = RoseOldRegime,
                isRecommended = verdict.recommendedRegime == TaxRegime.OLD,
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            RegimeBarRow(
                label = "New Regime",
                amount = verdict.newRegime.taxPayable,
                ratio = animatedNewRatio,
                barColor = EmeraldSavings,
                isRecommended = verdict.recommendedRegime == TaxRegime.NEW,
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            TextButton(
                onClick = { showBreakdown = !showBreakdown },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = if (showBreakdown) "Hide breakdown" else "View line-by-line breakdown",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            AnimatedVisibility(
                visible = showBreakdown,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = Spacing.sm)) {
                    HorizontalDivider(color = Neutral200)
                    Spacer(modifier = Modifier.height(Spacing.md))
                    Text(
                        text = "Detailed calculation breakdown",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(Spacing.sm))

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
                    HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.xs), color = Neutral200)
                    BreakdownRow("Total Tax Payable", verdict.oldRegime.taxPayable, verdict.newRegime.taxPayable, isBold = true)
                }
            }
        }
    }
}

@Composable
private fun RegimeBarRow(
    label: String,
    amount: Long,
    ratio: Float,
    barColor: Color,
    isRecommended: Boolean,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (isRecommended) {
                    Spacer(modifier = Modifier.padding(horizontal = Spacing.xs))
                    Text(
                        text = "Best",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSavings,
                    )
                }
            }
            Text(
                text = formatInr(amount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (isRecommended) EmeraldSavings else Neutral600,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.xs))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = Neutral200,
        )
    }
}

@Preview
@Composable
private fun HeroVerdictCardPreview() {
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
        HeroVerdictCard(verdict = sampleVerdict)
    }
}
