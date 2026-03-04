package com.occupationform.test.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.occupationform.test.presentation.state.OccupationFormState

@Preview(showBackground = true)
@Composable
fun OccupationFormPreview() {

    val previewState = OccupationFormState(
        companyName = "PT Digital Solusi",
        address = "Jl. Merdeka Raya No 12345",
        city = "Jakarta",
        phone = "0812345678",
        npwp = "123456789012345",
        isNextEnabled = true
    )

    MaterialTheme {
        OccupationFormContent(
            state = previewState,
            onCompanyChanged = {},
            onCompanySelected = {},
            hideSuggestions = {},
            onAddressChanged = {},
            onCityChanged = {},
            onPhoneChanged = {},
            onNpwpChanged = {},
            onNextClicked = {}
        )
    }
}