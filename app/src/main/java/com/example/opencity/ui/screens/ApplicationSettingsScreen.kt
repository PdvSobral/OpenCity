package com.example.opencity.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.opencity.R
import androidx.compose.ui.window.Dialog
import com.example.opencity.ui.components.TopBar
import com.example.opencity.ui.components.settings.SettingsAction
import com.example.opencity.ui.components.settings.SettingsDivider
import com.example.opencity.ui.components.settings.SettingsSection
import com.example.opencity.ui.components.settings.SettingsSwitch
import com.example.opencity.ui.components.settings.SettingsSingleFromMultiple
import com.example.opencity.ui.components.settings.SettingsOption
import com.example.opencity.models.enums.DarkModeType
import com.example.opencity.models.enums.MapOrientationMode
import com.example.opencity.data.AppSettings
import com.example.opencity.data.AppSettingsInterface
import com.example.opencity.data.LanguageRepositoryInterface
import com.example.opencity.data.Settings
import com.example.opencity.ui.components.settings.SettingsListOption
import com.example.opencity.ui.components.settings.SettingsSingleFromList
import com.example.opencity.ui.view_models.ApplicationSettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opencity.OpenCityApp
import com.example.opencity.models.AppLanguage
import com.example.opencity.ui.view_models.ui_states.ApplicationSettingsViewUiState
import com.example.opencity.ui.view_models.ui_states.MainViewUiState


@Composable
fun ApplicationSettingsScreen(
    onManageMarkers: () -> Unit = {},
    onOfflineMaps: () -> Unit = {},
    onReturn: () -> Unit = {},
    viewModel: ApplicationSettingsViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentSettings by viewModel.currentSettings.collectAsStateWithLifecycle()


    var animationsEnabled by rememberSaveable { mutableStateOf(true) }
    var heatmapEnabled by rememberSaveable { mutableStateOf(false) }
    var pathTracingEnabled by rememberSaveable { mutableStateOf(false) }


    when (uiState) {
        // TODO: make the loading screen
        is ApplicationSettingsViewUiState.Loading -> { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        is ApplicationSettingsViewUiState.Error -> TODO()
        is ApplicationSettingsViewUiState.Success -> {
            var showConfirmation by remember { mutableStateOf(false) }
            // Composable for onServerConfiguration
            if (showConfirmation) {
                Dialog(onDismissRequest = { showConfirmation = false }) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        tonalElevation = 6.dp
                    ) {
                        Column(Modifier.padding(24.dp)) {
                            Text("Change server?", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(16.dp))
                            Text("You will be logged out. Your local markers will not be lost.")

                            Spacer(Modifier.height(24.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showConfirmation = false }) { Text("Cancel") }
                                TextButton(
                                    onClick = {
                                        showConfirmation = false
                                        // TODO: call onLogOut()
                                        viewModel.setServerAddress("")
                                    }
                                ) { Text("Continue") }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                TopBar(tittle = stringResource(R.string.application_settings_screen_top_bar_title), stringResource(R.string.application_settings_screen_top_bar_description), true, onReturn)
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            SettingsSection(title = stringResource(R.string.settings_screen_appearance_section)) {
                                SettingsSingleFromMultiple(
                                    title = stringResource(R.string.settings_screen_interface_mode_title),
                                    description = stringResource(R.string.settings_screen_interface_mode_description),
                                    options = listOf(
                                        SettingsOption(
                                            value = DarkModeType.AUTO,
                                            title = stringResource(R.string.settings_screen_interface_automatic_title),
                                            description = stringResource(R.string.settings_screen_interface_automatic_description)
                                        ),
                                        SettingsOption(
                                            value = DarkModeType.LIGHT_MODE,
                                            title = stringResource(R.string.settings_screen_interface_light_mode_title),
                                            description = stringResource(R.string.settings_screen_interface_light_mode_description)
                                        ),
                                        SettingsOption(
                                            value = DarkModeType.DARK_MODE,
                                            title = stringResource(R.string.settings_screen_interface_dark_mode_title),
                                            description = stringResource(R.string.settings_screen_interface_dark_mode_description))
                                    ),
                                    selectedValue = currentSettings.themeMode,
                                    onValueSelected = { viewModel.setInterfaceMode(it)}
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_keepscreenon_switch_title),
                                    description = stringResource(R.string.settings_screen_keepscreenon_switch_description), //nao sei como meter o \n
                                    checked = currentSettings.keepScreenOn,
                                    onCheckedChange = { viewModel.saveKeepScreenOn(it) }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string.settings_screen_animation_switch_title),
                                    description = stringResource(R.string.settings_screen_animation_switch_description), //nao sei como meter o \n
                                    checked = animationsEnabled,
                                    onCheckedChange = { animationsEnabled = it }
                                )
                                SettingsDivider()
                                SettingsSingleFromList( // TODO: update to use language repo
                                    title = stringResource(R.string.application_settings_language_title),
                                    description = stringResource(R.string.application_settings_language_description),
                                    buttonText = stringResource(R.string.application_settings_language_button_text),
                                    listTittle = stringResource(R.string.application_settings_language_list_title),
                                    listButtonText = stringResource(R.string.application_settings_language_exit_button),
                                    currentItem = viewModel.getAppLanguage()?.let { SettingsListOption(it.tag, stringResource(it.labelRes)) } ?: SettingsListOption("", stringResource(R.string.language_system_default)),
                                    itemList = viewModel.getLanguages().map { language -> SettingsListOption(value = language.tag, optionString = stringResource(language.labelRes),) },
                                    // not very beautiful, but works. resets the app
                                    onValueSelected = { sixseven -> viewModel.setAppLanguage(AppLanguage(labelRes = R.string.language_system_default, tag = sixseven, flagRes = null)) }
                                )
                            }
                        }
                        item {
                            SettingsSection(title = stringResource(R.string.settings_screen_map_section)) {
                                SettingsSingleFromMultiple(
                                    title = stringResource(R.string. settings_screen_map_section_title),
                                    description = stringResource(R.string. settings_screen_map_section_description),
                                    options = listOf(
                                        SettingsOption(
                                            value = MapOrientationMode.NORTH_UP,
                                            title = stringResource(R.string. settings_screen_map_north_section_title),
                                            description = stringResource(R.string. settings_screen_map_north_section_description)
                                        ),
                                        SettingsOption(
                                            value = MapOrientationMode.MANUAL_ROTATION,
                                            title = stringResource(R.string. settings_screen_map_manual_section_title),
                                            description = stringResource(R.string. settings_screen_map_manual_section_description)
                                        ),
                                        SettingsOption(
                                            value = MapOrientationMode.COMPASS,
                                            title = stringResource(R.string. settings_screen_map_compass_section_title),
                                            description = stringResource(R.string. settings_screen_map_compass_section_description)
                                        )
                                    ),
                                    selectedValue = currentSettings.mapOrientationMode,
                                    onValueSelected = { viewModel.setMapOrientationMode(it) }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = stringResource(R.string. settings_screen_heatmap_section_title),
                                    description = stringResource(R.string. settings_screen_heatmap_section_description),
                                    checked = heatmapEnabled,
                                    onCheckedChange = { heatmapEnabled = it }
                                )
                                SettingsDivider()
                                SettingsSwitch(
                                    title = "Path tracing",       // nao traduzi porque vai ser para tirar
                                    description = "Show paths and routes on the map",
                                    checked = pathTracingEnabled,
                                    onCheckedChange = { pathTracingEnabled = it }
                                )
                                SettingsDivider()
                                SettingsAction(
                                    title = stringResource(R.string. settings_screen_offline_section_title),
                                    description = stringResource(R.string. settings_screen_offline_section_description),
                                    buttonText = stringResource(R.string. settings_screen_offline_section_button),
                                    onClick = onOfflineMaps
                                )
                                SettingsAction(
                                    title = stringResource(R.string. settings_screen_marker_section_title),
                                    description = stringResource(R.string. settings_screen_marker_section_description),
                                    buttonText = stringResource(R.string. settings_screen_marker_section_button),
                                    onClick = onManageMarkers
                                )
                            }
                        }
                        item {
                            SettingsSection(title = stringResource(R.string. settings_screen_server_section)) {
                                SettingsAction(
                                    title = stringResource(R.string. settings_screen_server_change_section_title),
                                    description =  stringResource(R.string. settings_screen_server_change_section_description),
                                    buttonText =  stringResource(R.string. settings_screen_server_change_section_button),
                                    onClick = { showConfirmation = true }
                                )
                            }
                        }
                    }
                }
            }
        }
        else -> throw Error("INVALID ApplicationSettingsViewUiState DETECTED!!")
    }
}
