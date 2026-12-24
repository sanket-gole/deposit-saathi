package com.depositpact.presentation.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.depositpact.R
import com.depositpact.domain.model.Cut
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Settlement
import com.depositpact.presentation.common.DateDialog
import com.depositpact.presentation.common.display
import java.time.LocalDate

@Composable
fun SettlementSection(
    settlement: Settlement,
    returnedOn: LocalDate?,
    onAddCut: (String, Money) -> Unit,
    onRemoveCut: (Cut) -> Unit,
    onReturned: (LocalDate?) -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var choosingDate by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.settlement_title), style = MaterialTheme.typography.titleLarge)
        AmountRow(stringResource(R.string.field_deposit), settlement.deposit)
        settlement.cuts.forEach { cut ->
            Column {
                AmountRow(cut.reason, cut.amount.copy(minorUnits = -cut.amount.minorUnits))
                if (returnedOn == null) {
                    TextButton(onClick = { onRemoveCut(cut) }) { Text(stringResource(R.string.cut_remove, cut.reason)) }
                }
            }
        }
        HorizontalDivider()
        AmountRow(stringResource(R.string.to_return), settlement.toReturn, MaterialTheme.typography.titleMedium)

        if (returnedOn == null) {
            if (settlement.toReturn.minorUnits > 0) {
                OutlinedButton(onClick = { adding = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.cut_add))
                }
            }
            Button(onClick = { choosingDate = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.mark_returned))
            }
        } else {
            Text(stringResource(R.string.returned_on, returnedOn.display()), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onReturned(null) }) { Text(stringResource(R.string.undo_returned)) }
        }
        // Honest until the owner can confirm on the web page.
        Text(
            stringResource(R.string.settlement_own_record),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (adding) {
        AddCutDialog(
            available = settlement.toReturn,
            onAdd = { reason, amount ->
                onAddCut(reason, amount)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
    if (choosingDate) DateDialog(LocalDate.now(), onPick = onReturned, onDismiss = { choosingDate = false })
}

@Composable
private fun AmountRow(label: String, amount: Money, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = style)
        Text(amount.format(), style = style)
    }
}

@Composable
private fun AddCutDialog(available: Money, onAdd: (String, Money) -> Unit, onDismiss: () -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    val money = Money.parse(amount, available.currencyCode)
    val amountOk = money != null && money.minorUnits in 1..available.minorUnits

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cut_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(stringResource(R.string.cut_reason)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(stringResource(R.string.cut_amount, available.currencyCode)) },
                    isError = amount.isNotEmpty() && !amountOk,
                    supportingText = {
                        Text(
                            if (amountOk) money.format() else stringResource(R.string.cut_limit, available.format()),
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (money != null) onAdd(reason.trim(), money) },
                enabled = reason.isNotBlank() && amountOk,
            ) { Text(stringResource(R.string.add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
