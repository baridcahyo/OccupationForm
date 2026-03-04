package com.occupationform.test.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.occupationform.test.presentation.state.OccupationFormState
import com.occupationform.test.utils.ClearableTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OccupationFormContent(
    state: OccupationFormState,
    onCompanyChanged: (String) -> Unit,
    onCompanySelected: (String) -> Unit,
    hideSuggestions: () -> Unit,
    onAddressChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onNpwpChanged: (String) -> Unit,
    onNextClicked: () -> Unit
) {

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Di mana kamu bekerja?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Isi detail tempat kerja kamu, termasuk nama resmi, alamat, dan nomor teleponnya.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = state.isSuggestionVisible,
                onExpandedChange = {},
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = state.companyName,
                    onValueChange = { onCompanyChanged(it) },
                    label = { Text("Nama tempat kerja") },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = state.isSuggestionVisible,
                    modifier = Modifier.exposedDropdownSize(),
                    onDismissRequest = { hideSuggestions() }
                ) {

                    state.suggestions.forEach { suggestion ->
                        DropdownMenuItem(
                            text = { Text(text = suggestion.name) },
                            onClick = {
                                onCompanySelected(suggestion.name)

                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        )
                    }
                }
            }
            Text(
                text = "Contoh: Bank Negara Indonesia",
                style = MaterialTheme.typography.bodySmall.copy(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    )
                ),
                modifier = Modifier.padding(0.dp)
            )

            state.companyError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ClearableTextField(
                value = state.address,
                onValueChange = onAddressChanged,
                label = "Alamat",
                isError = state.addressError != null,
                errorText = state.addressError
            )
            Text(
                text = "Contoh: Graha BNI Jl. Jend. Sudirman No. 1",
                style = MaterialTheme.typography.bodySmall.copy(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    )
                ),
                modifier = Modifier.padding(0.dp)
            )
        }

        ClearableTextField(
            value = state.city,
            onValueChange = onCityChanged,
            label = "Kota/Kabupaten",
            isError = state.cityError != null,
            errorText = state.cityError
        )

        OutlinedTextField(
            value = state.phone,
            onValueChange = onPhoneChanged,
            label = { Text("Nomor telepon") },
            isError = state.phoneError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    Text(
                        text = "+62",
                        color = Color.Cyan
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Arrow Down"
                    )
                }
            }
        )

        state.phoneError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        ClearableTextField(
            value = state.npwp,
            onValueChange = onNpwpChanged,
            label = "NPWP (opsional)",
            isError = state.npwpError != null,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        state.npwpError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onNextClicked,
            enabled = state.isNextEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }

    }

}