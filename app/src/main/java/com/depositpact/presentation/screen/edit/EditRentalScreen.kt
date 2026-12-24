package com.depositpact.presentation.screen.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.depositpact.R
import com.depositpact.domain.model.Countries
import com.depositpact.domain.model.Currencies
import com.depositpact.domain.model.PhoneNumbers
import com.depositpact.domain.model.RentalField
import com.depositpact.presentation.common.PickerField
import com.depositpact.presentation.common.PickerOption
import com.depositpact.presentation.common.display
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRentalScreen(onDone: () -> Unit, viewModel: EditRentalViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onDone() }
    val draft = state.draft
    val countries = remember { Countries.all.map { PickerOption(it, Countries.name(it)) }.sortedBy { it.name } }
    val currencies = remember {
        Currencies.all.map { PickerOption(it, "$it  ${Currency.getInstance(it).displayName}") }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.edit_title_new else R.string.edit_title)) },
                actions = { TextButton(onClick = onDone) { Text(stringResource(R.string.cancel)) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PickerField(R.string.field_country, Countries.name(draft.countryCode), countries) {
                viewModel.change(draft.withCountry(it))
            }
            Field(
                draft.address, { viewModel.change(draft.copy(address = it)) }, R.string.field_address,
                error = R.string.error_address.takeIf { RentalField.ADDRESS in state.errors },
            )
            PickerField(R.string.field_currency, draft.currencyCode, currencies) {
                viewModel.change(draft.copy(currencyCode = it))
            }
            Field(
                draft.deposit, { viewModel.change(draft.copy(deposit = it)) }, R.string.field_deposit,
                error = R.string.error_deposit.takeIf { RentalField.DEPOSIT in state.errors },
                keyboard = KeyboardType.Decimal,
                hint = draft.depositMoney?.format(),
            )
            DateField(
                draft.moveInDate, { viewModel.change(draft.copy(moveInDate = it)) }, R.string.field_move_in,
                error = R.string.error_move_in.takeIf { RentalField.MOVE_IN in state.errors },
            )
            DateField(
                draft.moveOutDate, { viewModel.change(draft.copy(moveOutDate = it)) }, R.string.field_move_out,
                error = R.string.error_move_out.takeIf { RentalField.MOVE_OUT in state.errors },
            )
            Field(
                draft.ownerName, { viewModel.change(draft.copy(ownerName = it)) }, R.string.field_owner_name,
                error = R.string.error_owner_name.takeIf { RentalField.OWNER_NAME in state.errors },
            )
            Field(
                draft.ownerPhone, { viewModel.change(draft.copy(ownerPhone = it)) }, R.string.field_owner_phone,
                error = R.string.error_owner_phone.takeIf { RentalField.OWNER_PHONE in state.errors },
                keyboard = KeyboardType.Phone,
                hint = draft.ownerPhoneE164?.let(PhoneNumbers::display),
                action = ImeAction.Done,
            )
            Button(onClick = viewModel::save, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Composable
private fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: Int,
    error: Int?,
    hint: String? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    action: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        isError = error != null,
        supportingText = (error?.let { stringResource(it) } ?: hint)?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            keyboardType = keyboard,
            imeAction = action,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(value: LocalDate?, onChange: (LocalDate) -> Unit, label: Int, error: Int?) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            val text = value?.display() ?: stringResource(R.string.choose_date)
            Text(stringResource(R.string.label_value, stringResource(label), text))
        }
        if (error != null) {
            Text(
                stringResource(error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
    if (open) {
        // The picker works in UTC milliseconds, so convert in UTC to avoid being a day off.
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = (value ?: LocalDate.now()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let {
                        onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    open = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(picker) }
    }
}
