package com.occupationform.test.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.occupationform.test.domain.usecase.GetCompanySuggestionsUseCase
import com.occupationform.test.presentation.state.OccupationFormState
import com.occupationform.test.utils.OccupationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class OccupationFormViewModel @Inject constructor(
    private val getSuggestions: GetCompanySuggestionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OccupationFormState())
    val uiState: StateFlow<OccupationFormState> = _uiState

    private val _event = MutableSharedFlow<UiEvent>()
    val event = _event.asSharedFlow()

    sealed class UiEvent {
        object ShowSuccessToast : UiEvent()
    }

    private val companyQuery = MutableStateFlow("")

    init {
        observeCompanyQuery()
    }

    private fun observeCompanyQuery() {
        viewModelScope.launch {
            companyQuery
                .debounce(500)
                .distinctUntilChanged()
                .filter { it.length >= 3 }
                .collectLatest { query ->
                    val result = getSuggestions(query)
                    _uiState.update {
                        it.copy(
                            suggestions = result,
                            isSuggestionVisible = result.isNotEmpty()
                        )
                    }
                }
        }
    }

    // COMPANY
    fun onCompanyChanged(value: String) {
        val error = OccupationValidator.validateCompanyName(value)

        _uiState.update {
            it.copy(
                companyName = value,
                companyError = error
            )
        }

        companyQuery.value = value

        if (value.length < 3) {
            _uiState.update {
                it.copy(
                    suggestions = emptyList(),
                    isSuggestionVisible = false
                )
            }
        }

        updateButtonState()
    }

    fun onCompanySelected(name: String) {
        _uiState.update {
            it.copy(
                companyName = name,
                companyError = null,
                isSuggestionVisible = false
            )
        }
        updateButtonState()
    }

    fun hideSuggestions() {
        _uiState.update {
            it.copy(isSuggestionVisible = false)
        }
    }

    // ADDRESS
    fun onAddressChanged(value: String) {
        val error = OccupationValidator.validateAddress(value)

        _uiState.update {
            it.copy(
                address = value,
                addressError = error
            )
        }
        updateButtonState()
    }

    // CITY
    fun onCityChanged(value: String) {
        val error = OccupationValidator.validateCity(value)

        _uiState.update {
            it.copy(
                city = value,
                cityError = error
            )
        }
        updateButtonState()
    }

    // PHONE
    fun onPhoneChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        val error = OccupationValidator.validatePhone(filtered)

        _uiState.update {
            it.copy(
                phone = filtered,
                phoneError = error
            )
        }
        updateButtonState()
    }

    // NPWP
    fun onNpwpChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        val error = OccupationValidator.validateNpwp(filtered)

        _uiState.update {
            it.copy(
                npwp = filtered,
                npwpError = error
            )
        }
        updateButtonState()
    }

    // NEXT BUTTON
    fun onNextClicked() {
        if (_uiState.value.isNextEnabled) {
            viewModelScope.launch {
                _event.emit(UiEvent.ShowSuccessToast)
            }
        } else {
            validateAllFields()
        }
    }

    // the function is public for testing purpose.
    fun validateAllFields() {
        val state = _uiState.value

        val companyError = OccupationValidator.validateCompanyName(state.companyName)
        val addressError = OccupationValidator.validateAddress(state.address)
        val cityError = OccupationValidator.validateCity(state.city)
        val phoneError = OccupationValidator.validatePhone(state.phone)
        val npwpError = OccupationValidator.validateNpwp(state.npwp)

        _uiState.update {
            it.copy(
                companyError = companyError,
                addressError = addressError,
                cityError = cityError,
                phoneError = phoneError,
                npwpError = npwpError
            )
        }

        updateButtonState()
    }

    // BUTTON STATE
    private fun updateButtonState() {
        val state = _uiState.value

        val requiredFieldsFilled =
            state.companyName.isNotBlank() &&
                    state.address.isNotBlank() &&
                    state.city.isNotBlank() &&
                    state.phone.isNotBlank()

        val noError =
            state.companyError == null &&
                    state.addressError == null &&
                    state.cityError == null &&
                    state.phoneError == null &&
                    state.npwpError == null

        _uiState.update {
            it.copy(
                isNextEnabled = requiredFieldsFilled && noError
            )
        }
    }

}