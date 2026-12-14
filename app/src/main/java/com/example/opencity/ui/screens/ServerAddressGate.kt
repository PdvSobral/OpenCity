package com.example.opencity.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.opencity.R
import com.example.opencity.models.LanguageOption
import com.example.opencity.ui.components.mainview.AddressForm
import com.example.opencity.ui.components.mainview.Instructions
import com.example.opencity.ui.components.mainview.LanguageSelectorButton
import com.example.opencity.ui.view_models.MainViewModel
import com.example.opencity.ui.view_models.ServerStatusResult
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


@Composable
fun ServerAddressGate(
    viewModel: MainViewModel
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingHttpAddress by remember { mutableStateOf<String?>(null) }
    var serverStatus by remember { mutableStateOf<ServerStatusResult?>(null) }
    var addressBeingChecked by remember { mutableStateOf<String?>(null) }
    var addressToConfirm by remember { mutableStateOf<String?>(null) }
    var showServerCheckFailure by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun clearCheckState() {
        serverStatus = null
        addressBeingChecked = null
        addressToConfirm = null
        showServerCheckFailure = false
    }

    fun saveAddress(address: String) {
        // Persist the address only after the user confirms it or chooses Ignore.
        viewModel.setServerAddress(address)
        pendingHttpAddress = null
        clearCheckState()
    }

    fun checkAddress(address: String) {
        if (isChecking) return
        pendingHttpAddress = null
        serverStatus = null
        addressBeingChecked = address
        addressToConfirm = null
        showServerCheckFailure = false
        isChecking = true

        // Temporarily use this address to request its server status.
        viewModel.setApiAddress(address)

        scope.launch {
            try {
                val result = viewModel.getServerStatus()
                serverStatus = result
                when (result) {
                    // Show the received data and wait for user confirmation.
                    is ServerStatusResult.Success -> { addressToConfirm = address }
                    is ServerStatusResult.Failure -> { showServerCheckFailure = true }
                }
            }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                serverStatus = null
                showServerCheckFailure = true
            } finally { isChecking = false }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surface))),
        contentAlignment = Alignment.Center
    ) {
        LanguageSelectorButton(
            languages = listOf( // TODO: Pull from LanguageRepository
                LanguageOption(stringResource(R.string.language_system_default), null, null),
                LanguageOption(stringResource(R.string.language_english), R.drawable.flag_en, "en"),
                LanguageOption(stringResource(R.string.language_portuguese), R.drawable.flag_pt_pt, "pt-PT")
            ),
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth().widthIn(max = 1000.dp).padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Instructions()
                HorizontalDivider()
                val errorStr = stringResource(R.string.invalid_server_address)
                AddressForm(
                    input = input,
                    error = error,
                    onInputChange = { input = it; error = null },
                    onContinue = {
                        val address = input.trim()
                        val uri = address.toUri()
                        val scheme = uri.scheme?.lowercase()
                        if (scheme !in listOf("http", "https") || uri.host.isNullOrBlank()) { error = errorStr }
                        else if (scheme == "http") { pendingHttpAddress = address }
                        else { checkAddress(address) }
                    }
                )
            }
        }
    }
    pendingHttpAddress?.let { address ->
        AlertDialog(
            onDismissRequest = { pendingHttpAddress = null },
            title = { Text(stringResource(R.string.http_dialog_title)) },
            text = { Text(stringResource(R.string.http_dialog_message)) },
            confirmButton = { Button(onClick = { checkAddress(address) }) { Text(stringResource(R.string.continue_with_http)) } },
            dismissButton = { TextButton(onClick = { pendingHttpAddress = null }) { Text(stringResource(R.string.go_back)) } }
        )
    }
    if (isChecking) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.checking_server_title)) },
            text = { Text(stringResource(R.string.checking_server_message)) },
            confirmButton = {}
        )
    }
    val failedAddress = addressBeingChecked
    if (!isChecking && showServerCheckFailure && failedAddress != null) {
        AlertDialog(
            onDismissRequest = { clearCheckState() },
            title = { Text(stringResource(R.string.server_check_failed_title)) },
            text = { Text(stringResource(R.string.server_check_failed_message)) },
            confirmButton = { Button(onClick = { checkAddress(failedAddress) }) { Text(stringResource(R.string.retry)) } },
            dismissButton = {
                Row {
                    TextButton(onClick = { saveAddress(failedAddress) }) { Text(stringResource(R.string.ignore)) }
                    TextButton(onClick = { clearCheckState() }) { Text(stringResource(R.string.try_another)) }
                }
            }
        )
    }
    val confirmedAddress = addressToConfirm
    val status = (serverStatus as? ServerStatusResult.Success)?.status
    if (!isChecking && confirmedAddress != null && status != null) {
        AlertDialog(
            onDismissRequest = { clearCheckState() },
            title = { Text(stringResource(R.string.server_status_received_title)) },
            text = {
                Column( verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${stringResource(R.string.server_status_label)}: " + status.status)
                    Text("${stringResource(R.string.server_version_label)}: " + status.version)
                    Text("${stringResource(R.string.anonymous_allowed_label)}: " + stringResource(if (status.anonymous_allowed) { R.string.yes } else { R.string.no }))
                    Text("${stringResource(R.string.rsa_enabled_label)}: " + stringResource(if (status.rsa_enabled) { R.string.yes } else { R.string.no }))
                }
            },
            confirmButton = { Button(onClick = { saveAddress(confirmedAddress) }) { Text(stringResource(R.string.use_this_server)) } },
            dismissButton = {TextButton(onClick = { clearCheckState() }) { Text(stringResource(R.string.try_another)) } }
        )
    }
}
