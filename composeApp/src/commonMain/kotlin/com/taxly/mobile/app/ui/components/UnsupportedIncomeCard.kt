package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.taxly.mobile.app.ui.theme.AmberBg
import com.taxly.mobile.app.ui.theme.AmberText
import com.taxly.mobile.app.ui.theme.CardCorner
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import com.taxly.mobile.tax.UnsupportedIncomeSource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun UnsupportedIncomeCard(
    sources: Set<UnsupportedIncomeSource>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CardCorner),
        colors = CardDefaults.cardColors(containerColor = AmberBg),
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Text(
                text = "Specialised Calculation Required",
                style = MaterialTheme.typography.titleMedium,
                color = AmberText,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Taxly is optimized for salaried taxpayers in FY 2026-27. Selected sources (${sources.joinToString { it.name }}) require custom tax schedules.",
                style = MaterialTheme.typography.bodySmall,
                color = AmberText,
            )
        }
    }
}

@Preview
@Composable
private fun UnsupportedIncomeCardPreview() {
    TaxlyTheme {
        UnsupportedIncomeCard(sources = setOf(UnsupportedIncomeSource.CAPITAL_GAINS, UnsupportedIncomeSource.CRYPTO_ASSETS))
    }
}
