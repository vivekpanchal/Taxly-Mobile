package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.toLongOrZero
import com.taxly.mobile.app.ui.theme.AmberBg
import com.taxly.mobile.app.ui.theme.AmberTip
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DeductionOptimizationCard(
    state: TaxInputState,
    modifier: Modifier = Modifier,
) {
    val nps = state.section80Ccd1BNpsInput.toLongOrZero()
    val sec80c = state.section80CInvestmentsInput.toLongOrZero() + state.employeeProvidentFundInput.toLongOrZero()

    val tips = mutableListOf<String>()

    if (nps < 50_000L) {
        val remainingNps = 50_000L - nps
        tips.add("Investing ₹${remainingNps} in NPS under Sec 80CCD(1B) could save you up to ₹${(remainingNps * 0.312).toLong()} extra in tax under the Old Regime!")
    }

    if (sec80c < 150_000L) {
        val remaining80c = 150_000L - sec80c
        tips.add("You have ₹${remaining80c} remaining in your Sec 80C limit (PPF, ELSS, EPF).")
    }

    if (tips.isEmpty()) return

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = AmberBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text("💡", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "TAX SAVING TIP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E),
                    letterSpacing = 1.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                tips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        fontSize = 12.sp,
                        color = Color(0xFF78350F),
                        lineHeight = 16.sp,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DeductionOptimizationCardPreview() {
    TaxlyTheme {
        DeductionOptimizationCard(state = TaxInputState())
    }
}
