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
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.formatInr
import com.taxly.mobile.app.ui.theme.EmeraldBg
import com.taxly.mobile.app.ui.theme.EmeraldSavings
import com.taxly.mobile.app.ui.theme.IndigoDark
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.RoseOldRegime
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
    val isNewRecommended = verdict.recommendedRegime == TaxRegime.NEW
    val isSame = verdict.annualSavings == 0L

    val maxTax = maxOf(verdict.oldRegime.taxPayable, verdict.newRegime.taxPayable, 1L).toFloat()
    val oldTaxRatio = (verdict.oldRegime.taxPayable / maxTax).coerceIn(0.05f, 1.0f)
    val newTaxRatio = (verdict.newRegime.taxPayable / maxTax).coerceIn(0.05f, 1.0f)

    val animatedOldRatio by animateFloatAsState(targetValue = oldTaxRatio, animationSpec = tween(600))
    val animatedNewRatio by animateFloatAsState(targetValue = newTaxRatio, animationSpec = tween(600))

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Hero Savings Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = if (isSame) {
                            Brush.horizontalGradient(listOf(Color(0xFF6B7280), Color(0xFF4B5563)))
                        } else {
                            Brush.horizontalGradient(listOf(IndigoPrimary, IndigoDark))
                        },
                    )
                    .padding(16.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isSame) "BOTH REGIMES ARE EQUAL" else "🏆 RECOMMENDED REGIME",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = verdict.recommendedRegime.name + " REGIME",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!isSame) {
                        Text(
                            text = "Save ${formatInr(verdict.annualSavings)}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = EmeraldSavings,
                        )
                        Text(
                            text = "per year by switching to ${verdict.recommendedRegime.name} Regime",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    } else {
                        Text(
                            text = "Tax Payable: ${formatInr(verdict.newRegime.taxPayable)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Regime Battle Section
            Text(
                text = "⚔️ REGIME BATTLE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Old Regime Bar
            RegimeBarRow(
                label = "Old Regime",
                amount = verdict.oldRegime.taxPayable,
                ratio = animatedOldRatio,
                barColor = RoseOldRegime,
                isRecommended = verdict.recommendedRegime == TaxRegime.OLD,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // New Regime Bar
            RegimeBarRow(
                label = "New Regime",
                amount = verdict.newRegime.taxPayable,
                ratio = animatedNewRatio,
                barColor = EmeraldSavings,
                isRecommended = verdict.recommendedRegime == TaxRegime.NEW,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Toggle Breakdown Button
            TextButton(
                onClick = { showBreakdown = !showBreakdown },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = if (showBreakdown) "Hide Line-by-Line Breakdown ▲" else "View Line-by-Line Breakdown ▼",
                    fontWeight = FontWeight.Bold,
                )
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
                        text = "Detailed Calculation Breakdown",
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
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (isRecommended) {
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(" (Best)", fontSize = 12.sp, color = EmeraldSavings, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = formatInr(amount),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isRecommended) EmeraldSavings else Color.DarkGray,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = barColor,
            trackColor = Color(0xFFE5E7EB),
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
