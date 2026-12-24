package com.depositpact.presentation.screen.detail

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.depositpact.R
import com.depositpact.domain.model.Countries
import com.depositpact.domain.model.PhoneNumbers
import com.depositpact.domain.model.PhotoPhase
import com.depositpact.domain.model.Settlement
import com.depositpact.text.display
import java.io.File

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
    val report by viewModel.report.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(report) {
        (report as? ReportState.Ready)?.let {
            sharePdf(context, it.file)
            viewModel.reportShared()
        }
    }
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
        // The two come from separate queries, so for a moment they can disagree about the currency.
        val settlement = Settlement(item.deposit, cuts.filter { it.amount.currencyCode == item.deposit.currencyCode })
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
                settlement,
                item.returnedOn,
                viewModel::addCut,
                viewModel::removeCut,
                viewModel::setReturned,
            )
            if (item.returnedOn == null) {
                val message = stringResource(
                    R.string.owner_message,
                    item.ownerName,
                    item.address,
                    item.moveOutDate.display(),
                    settlement.toReturn.format(),
                )
                OutlinedButton(onClick = { shareText(context, message) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.remind_owner))
                }
            }
            OutlinedButton(
                onClick = viewModel::createReport,
                enabled = report != ReportState.Creating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(if (report == ReportState.Creating) R.string.report_creating else R.string.report_share))
            }
            if (report == ReportState.Failed) {
                Text(stringResource(R.string.report_failed), color = MaterialTheme.colorScheme.error)
            }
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

private fun shareText(context: Context, message: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, message)
    context.startActivity(Intent.createChooser(send, context.getString(R.string.remind_owner)))
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri) // Lets the share sheet itself read the file for a preview.
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, context.getString(R.string.report_share)))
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
