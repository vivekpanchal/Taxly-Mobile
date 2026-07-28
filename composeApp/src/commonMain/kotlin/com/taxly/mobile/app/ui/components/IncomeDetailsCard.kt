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
fun IncomeDetailsCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("💼 Annual Salary Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            NumberInputField(
                label = "Gross Taxable Salary",
                value = state.taxableSalaryInput,
                onValueChange = { onStateChange(state.copy(taxableSalaryInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Basic Salary",
                value = state.basicSalaryInput,
                onValueChange = { onStateChange(state.copy(basicSalaryInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "House Rent Allowance (HRA) Received",
                value = state.houseRentAllowanceInput,
                onValueChange = { onStateChange(state.copy(houseRentAllowanceInput = it)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            NumberInputField(
                label = "Employee Provident Fund (EPF) Contribution",
                value = state.employeeProvidentFundInput,
                onValueChange = { onStateChange(state.copy(employeeProvidentFundInput = it)) },
            )
        }
    }
}

@Preview
@Composable
private fun IncomeDetailsCardPreview() {
    TaxlyTheme {
        IncomeDetailsCard(
            state = TaxInputState(),
            onStateChange = {},
        )
    }
}
