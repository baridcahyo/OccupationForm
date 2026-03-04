package com.occupationform.test.presentation.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.occupationform.test.presentation.viewmodel.OccupationFormViewModel

@Composable
fun OccupationPage(viewModel: OccupationFormViewModel) {

    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    OccupationFormContent(
        state = state,
        onCompanyChanged = viewModel::onCompanyChanged,
        onCompanySelected = viewModel::onCompanySelected,
        hideSuggestions = viewModel::hideSuggestions,
        onAddressChanged = viewModel::onAddressChanged,
        onCityChanged = viewModel::onCityChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onNpwpChanged = viewModel::onNpwpChanged,
        onNextClicked = viewModel::onNextClicked
    )

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is OccupationFormViewModel.UiEvent.ShowSuccessToast -> {
                    Toast.makeText(
                        context,
                        "Form berhasil divalidasi!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

}