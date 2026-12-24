package com.depositpact.presentation.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.depositpact.R
import com.depositpact.domain.model.Countries
import com.depositpact.domain.model.PhoneNumbers
import com.depositpact.domain.model.PhotoPhase
import com.depositpact.domain.model.Settlement
import com.depositpact.presentation.common.display

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalDetailScreen(
    onTakePhotos: (PhotoPhase) -> Unit,
    onOpenPhoto: (String) -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    viewModel: RentalDetailViewModel = hiltViewModel(),
) {
    val rental by viewModel.rental.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val cuts by viewModel.cuts.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                actions = {
                    // A finished record stays as it is until "returned" is undone.
                    if (rental?.returnedOn == null) {
                        TextButton(onClick = onEdit) { Text(stringResource(R.string.edit)) }
                    }
                    TextButton(onClick = onBack) { Text(stringResource(R.string.close)) }
                },
            )
        },
    ) { padding ->
        val item = rental ?: return@Scaffold
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(item.address, style = MaterialTheme.typography.headlineMedium)
            Info(R.string.field_country, Countries.name(item.countryCode))
            Info(R.string.field_deposit, item.deposit.format())
            Info(R.string.field_move_in, item.moveInDate.display())
            Info(R.string.field_move_out, item.moveOutDate.display())
            Info(R.string.field_owner_name, item.ownerName)
            Info(R.string.field_owner_phone, PhoneNumbers.display(item.ownerPhone))
            PhotoSection(photos, onTakePhotos, onOpenPhoto)
            SettlementSection(
                // The two come from separate queries, so for a moment they can disagree about the currency.
                Settlement(item.deposit, cuts.filter { it.amount.currencyCode == item.deposit.currencyCode }),
                item.returnedOn,
                viewModel::addCut,
                viewModel::removeCut,
                viewModel::setReturned,
            )
            TextButton(onClick = { confirmDelete = true }) {
                Text(stringResource(R.string.delete_room), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onBack)
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Info(label: Int, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
