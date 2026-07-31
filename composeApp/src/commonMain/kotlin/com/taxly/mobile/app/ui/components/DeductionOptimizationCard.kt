package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.toLongOrZero
import com.taxly.mobile.app.ui.theme.AmberBg
import com.taxly.mobile.app.ui.theme.AmberText
import com.taxly.mobile.app.ui.theme.AmberTip
import com.taxly.mobile.app.ui.theme.CardCorner
import com.taxly.mobile.app.ui.theme.Spacing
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
        tips.add("Investing ₹$remainingNps in NPS under Sec 80CCD(1B) could save you up to ₹${(remainingNps * 0.312).toLong()} extra in tax under the Old Regime.")
    }

    if (sec80c < 150_000L) {
        val remaining80c = 150_000L - sec80c
        tips.add("You have ₹$remaining80c remaining in your Sec 80C limit (PPF, ELSS, EPF).")
    }

    if (tips.isEmpty()) return

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CardCorner),
        colors = CardDefaults.elevatedCardColors(containerColor = AmberBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(AmberTip),
            )
            Column(modifier = Modifier.padding(Spacing.md)) {
                Text(
                    text = "TAX SAVING TIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberText,
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                tips.forEach { tip ->
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberText,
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
