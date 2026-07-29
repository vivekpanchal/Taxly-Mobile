package com.taxly.mobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.taxly.mobile.app.formatInr
import com.taxly.mobile.app.ui.theme.IndigoPrimary
import com.taxly.mobile.app.ui.theme.Neutral600
import com.taxly.mobile.app.ui.theme.Spacing
import com.taxly.mobile.app.ui.theme.TaxlyTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun NumberInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        prefix = { Text("₹ ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IndigoPrimary,
            cursorColor = IndigoPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun BreakdownRow(
    label: String,
    oldVal: Long,
    newVal: Long,
    isBold: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) MaterialTheme.colorScheme.onSurface else Neutral600,
            modifier = Modifier.weight(1.4f),
        )
        Text(
            text = formatInr(oldVal),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = formatInr(newVal),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun NumberInputFieldPreview() {
    TaxlyTheme {
        NumberInputField(
            label = "Gross Taxable Salary",
            value = "1200000",
            onValueChange = {},
        )
    }
}

@Preview
@Composable
private fun BreakdownRowPreview() {
    TaxlyTheme {
        BreakdownRow(
            label = "Standard Deduction",
            oldVal = 75000,
            newVal = 75000,
            isBold = true,
        )
    }
}
