package com.example.opencity.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opencity.R
import com.example.opencity.ui.components.TopBar
import com.example.opencity.ui.components.settings.SettingsDivider
import com.example.opencity.ui.components.settings.SettingsSection
import com.example.opencity.ui.components.settings.SettingsSwitch
import com.example.opencity.data.AppSettings
import com.example.opencity.data.AppSettingsInterface
import com.example.opencity.ui.view_models.SettingsViewModel
import com.example.opencity.ui.view_models.ui_states.SettingsViewUiState


@Composable
fun NotificationSettingsScreen(
    onReturn: () -> Unit = {},
    viewModel: SettingsViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentSettings by viewModel.currentSettings.collectAsStateWithLifecycle()

    var nearbyNotifications by rememberSaveable { mutableStateOf(true) }
    var reportUpdates by rememberSaveable { mutableStateOf(true) }
    var commentNotifications by rememberSaveable { mutableStateOf(true) }
    var highSeverityNotifications by rememberSaveable { mutableStateOf(false) }


    when (uiState) {
        // TODO: make the loading screen
        is SettingsViewUiState.Loading -> { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        is SettingsViewUiState.Error -> TODO()
        is SettingsViewUiState.Success -> {
            /* Here would be the remember for the confirmations/other stuff */

            Column(modifier = Modifier.fillMaxSize()) {
                TopBar(tittle = stringResource(R.string.notification_settings_screen_top_bar_title), stringResource(R.string.notification_settings_screen_top_bar_description), true, onReturn)
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            SettingsSection(title = stringResource(R.string.settings_screen_notifications_section)) {
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_notifications_section_nearby_reports_switch_title),
                                    description = stringResource(R.string.settings_screen_notifications_section_nearby_reports_switch_description),
                                    checked = nearbyNotifications,
                                    onCheckedChange = { nearbyNotifications = it }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_notifications_section_report_updates_switch_title),
                                    description = stringResource(R.string.settings_screen_notifications_section_report_updates_switch_description),
                                    checked = reportUpdates,
                                    onCheckedChange = { reportUpdates = it }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_notifications_section_comments_switch_title),
                                    description = stringResource(R.string.settings_screen_notifications_section_comments_switch_description),
                                    checked = commentNotifications,
                                    onCheckedChange = { commentNotifications = it }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_notifications_section_high_severity_reports_switch_title),
                                    description = stringResource(R.string.settings_screen_notifications_section_high_severity_reports_switch_description),
                                    checked = highSeverityNotifications,
                                    onCheckedChange = { highSeverityNotifications = it }
                                )
                            }
                        }
                    }
                }
            }
        }
        else -> throw Error("INVALID SettingsViewModel DETECTED!!")
    }
}
