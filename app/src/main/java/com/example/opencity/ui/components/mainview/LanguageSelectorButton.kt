package com.example.opencity.ui.components.mainview

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.opencity.models.AppLanguage


@Composable
fun LanguageSelectorButton(
    currentlySelected: AppLanguage?,
    languages: List<AppLanguage>,
    modifier: Modifier = Modifier,
    onSelect: (AppLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Button(onClick = { expanded = true }) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                currentlySelected?.flagRes?.let { flag ->
                    Image(
                        painter = painterResource(flag),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                } ?: Text("🌐") // if no flag, put a globe
                if (currentlySelected != null) { Text(stringResource(currentlySelected.labelRes)) }
                else { Text("Language") }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            languages.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            option.flagRes?.let { flag ->
                                Image(
                                    painter = painterResource(flag),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            } ?: Text("🌐")
                            Text(stringResource(option.labelRes))
                        }
                    },
                    onClick = { expanded = false; onSelect(option) }
                )
            }
        }
    }
}
