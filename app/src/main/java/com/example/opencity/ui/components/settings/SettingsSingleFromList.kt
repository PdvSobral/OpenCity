package com.example.opencity.ui.components.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.opencity.R


data class SettingsListOption<T>(
    val value: T,
    val optionString: String
)

@Composable
fun <T> SettingsSingleFromList(
    title: String,
    description: String,
    buttonText: String,
    listTittle: String,
    listButtonText: String,

    currentItem: SettingsListOption<T>,
    itemList: List<SettingsListOption<T>>,
    onValueSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                // Maybe later pull it out
                text = "${stringResource(R.string.settings_component_singlefromlist_current)}: ${currentItem.optionString}",
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = {showLanguageDialog = showLanguageDialog==false}) { Text(text = buttonText) }
    }
    if (showLanguageDialog) {
        ListDialog(
            itens = itemList,
            selectedLanguage = currentItem,
            listTittle = listTittle,
            listButtonText = listButtonText,
            onItemSelected = { onValueSelected(it.value) },
            onDismiss = { showLanguageDialog = false },
        )
    }
}

@Composable
private fun <T> ListDialog(
    itens: List<SettingsListOption<T>>,
    selectedLanguage: SettingsListOption<T>,
    onItemSelected: (SettingsListOption<T>) -> Unit,
    onDismiss: () -> Unit,
    listTittle: String,
    listButtonText: String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(listTittle) },
        text = {
            LazyColumn {
                items(itens) { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onItemSelected(language) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = language.value == selectedLanguage.value,
                            onClick = null
                        )
                        Text(
                            text = language.optionString,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(listButtonText) } }
    )
}


@Preview(showBackground = true)
@Composable
private fun SettingsSingleFromListPreview() {
    var currentLanguage by rememberSaveable { mutableStateOf("en") }
    SettingsSingleFromList(
        title = "Title",
        description = "Linguaje da application",
        buttonText = "Change",
        listTittle = "Seplecionar:",
        listButtonText = "Cancelation",
        currentItem = SettingsListOption(value = currentLanguage, optionString = currentLanguage),
        itemList = listOf(
            SettingsListOption(value = "pt-pt", optionString = "Portuguese"),
            SettingsListOption(value = "en", optionString = "English"),
            SettingsListOption(value = "", optionString = "System Default")
        ),
        onValueSelected = {currentLanguage = it},
    )
}
