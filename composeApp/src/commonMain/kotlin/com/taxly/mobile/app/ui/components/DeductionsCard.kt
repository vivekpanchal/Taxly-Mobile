package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DeductionsCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("📝 Tax Deductions (Old Regime)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            NumberInputField(
                label = "Sec 80C Other Investments (PPF, ELSS, LIC, etc.)",
                value = state.section80CInvestmentsInput,
                onValueChange = { onStateChange(state.copy(section80CInvestmentsInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Sec 80D Health Insurance (Self & Family)",
                value = state.section80DForSelfAndFamilyInput,
                onValueChange = { onStateChange(state.copy(section80DForSelfAndFamilyInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Sec 80D Health Insurance (Parents)",
                value = state.section80DForParentsInput,
                onValueChange = { onStateChange(state.copy(section80DForParentsInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Sec 80CCD(1B) National Pension System (NPS)",
                value = state.section80Ccd1BNpsInput,
                onValueChange = { onStateChange(state.copy(section80Ccd1BNpsInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Self-Occupied Home Loan Interest",
                value = state.selfOccupiedHomeLoanInterestInput,
                onValueChange = { onStateChange(state.copy(selfOccupiedHomeLoanInterestInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Savings Account Interest Income",
                value = state.savingsInterestIncomeInput,
                onValueChange = { onStateChange(state.copy(savingsInterestIncomeInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Education Loan Interest",
                value = state.eligibleEducationLoanInterestInput,
                onValueChange = { onStateChange(state.copy(eligibleEducationLoanInterestInput = it)) },
            )
        }
    }
}

@Preview
@Composable
private fun DeductionsCardPreview() {
    TaxlyTheme {
        DeductionsCard(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
