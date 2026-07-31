package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.taxly.mobile.app.TaxInputState
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun IncomeDetailsCard(
    state: TaxInputState,
    onStateChange: (TaxInputState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text("Annual Salary Details", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(Spacing.md))

        NumberInputField(
            label = "Gross Taxable Salary",
            value = state.taxableSalaryInput,
            onValueChange = { onStateChange(state.copy(taxableSalaryInput = it)) },
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        NumberInputField(
            label = "Basic Salary",
            value = state.basicSalaryInput,
            onValueChange = { onStateChange(state.copy(basicSalaryInput = it)) },
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        NumberInputField(
            label = "House Rent Allowance (HRA) Received",
            value = state.houseRentAllowanceInput,
            onValueChange = { onStateChange(state.copy(houseRentAllowanceInput = it)) },
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        NumberInputField(
            label = "Employee Provident Fund (EPF) Contribution",
            value = state.employeeProvidentFundInput,
            onValueChange = { onStateChange(state.copy(employeeProvidentFundInput = it)) },
        )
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
