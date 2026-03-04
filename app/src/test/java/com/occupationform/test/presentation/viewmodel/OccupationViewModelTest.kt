package com.occupationform.test.presentation.viewmodel

import com.occupationform.test.domain.model.CompanySuggestion
import com.occupationform.test.domain.usecase.GetCompanySuggestionsUseCase
import com.occupationform.test.presentation.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class OccupationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: OccupationFormViewModel
    private lateinit var useCase: GetCompanySuggestionsUseCase

    @Before
    fun setup() {
        useCase = mock()
        viewModel = OccupationFormViewModel(useCase)
    }

    @Test
    fun initStateShouldBeInvalid() = runTest {
        val state = viewModel.uiState.value

        assertFalse(state.isNextEnabled)
        assertEquals("", state.companyName)
        assertEquals("", state.address)
    }

    // Success All Scenario
    @Test
    fun whenCompanyAndAddressValidThenIsNextEnabledShouldBeTrue() = runTest {

        // Arrange
        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        // Act
        viewModel.onCompanyChanged("PT Maju Jaya")
        viewModel.onAddressChanged("Jl Sudirman No 1")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("08123456789")

        advanceUntilIdle()

        val state = viewModel.uiState.value

        // Assert
        assertTrue(state.isNextEnabled)
    }

    // Company Invalid
    @Test
    fun whenCompanyLessThan3CharactersThenIsNextEnabledShouldBeFalse() = runTest {

        viewModel.onCompanyChanged("PT")
        viewModel.onAddressChanged("Jl Sudirman No 1")

        val state = viewModel.uiState.value

        assertFalse(state.isNextEnabled)
    }

    // Address Invalid
    @Test
    fun whenAddressLessThan3CharactersThenIsNextEnabledShouldBeFalse() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        viewModel.onCompanyChanged("PT Maju Jaya")
        viewModel.onAddressChanged("Jl")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("08123456789")

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isNextEnabled)
    }

    // Company & Address Invalid
    @Test
    fun whenCompanyAndAddressInvalidThenIsNextEnabledShouldBeFalse() = runTest {

        viewModel.onCompanyChanged("PT")
        viewModel.onAddressChanged("Jl")

        val state = viewModel.uiState.value

        assertFalse(state.isNextEnabled)
    }

    // Validation Button Test
    @Test
    fun whenStateChangesFromInvalidToValidThenIsNextEnabledShouldUpdateCorrectly() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        // Initially invalid
        viewModel.onCompanyChanged("PT")
        viewModel.onAddressChanged("Jl")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("08123456789")

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isNextEnabled)

        // Fix company
        viewModel.onCompanyChanged("PT Maju")

        assertFalse(viewModel.uiState.value.isNextEnabled)

        // Fix address
        viewModel.onAddressChanged("Jl Sudirman")

        assertTrue(viewModel.uiState.value.isNextEnabled)
    }

    // Suggestion FLow Test
    @Test
    fun whenCompanyLengthMoreThan3ThenSuggestionCalled() = runTest {

        whenever(useCase.invoke("PT Maju"))
            .thenReturn(listOf(CompanySuggestion("PT Maju Jaya")))

        viewModel.onCompanyChanged("PT Maju")

        advanceTimeBy(500)
        advanceUntilIdle()

        verify(useCase).invoke("PT Maju")

        val state = viewModel.uiState.value

        assertTrue(state.isSuggestionVisible)
        assertEquals(1, state.suggestions.size)
    }

    // Suggestion Not Called Test
    @Test
    fun whenCompanyLengthLessThan3ThenSuggestionNotCalled() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(listOf(CompanySuggestion("PT Berkah Jaya")))

        viewModel.onCompanyChanged("PT")

        advanceTimeBy(500)
        advanceUntilIdle()

        verify(useCase, never()).invoke(any())

        val state = viewModel.uiState.value

        assertTrue(state.suggestions.isEmpty())
        assertFalse(state.isSuggestionVisible)
    }

    // Suggestion Empty Test
    @Test
    fun whenCompanyLengthAtLeast3AndResultEmptyThenSuggestionHidden() = runTest {

        whenever(useCase.invoke("PT Maju"))
            .thenReturn(emptyList())

        viewModel.onCompanyChanged("PT Maju")

        advanceTimeBy(500)
        advanceUntilIdle()

        verify(useCase).invoke("PT Maju")

        val state = viewModel.uiState.value

        assertTrue(state.suggestions.isEmpty())
        assertFalse(state.isSuggestionVisible)
    }

    // Button Test Success - All Field Valid & Button Enable
    @Test
    fun whenAllFieldsValidThenNoErrorsAndNextEnabled() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        viewModel.onCompanyChanged("PT Maju Jaya")
        viewModel.onAddressChanged("Jl Sudirman No 1")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("08123456789")
        viewModel.onNpwpChanged("123456789012345")

        viewModel.validateAllFields()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        // Assert - semua error null
        assertNull(state.companyError)
        assertNull(state.addressError)
        assertNull(state.cityError)
        assertNull(state.phoneError)
        assertNull(state.npwpError)

        assertTrue(state.isNextEnabled)
    }

    // Button Test Fail - One Field Invalid & Button Disable
    @Test
    fun whenPhoneInvalidThenErrorShownAndNextDisabled() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        viewModel.onCompanyChanged("PT Maju Jaya")
        viewModel.onAddressChanged("Jl Sudirman No 1")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("") // invalid
        viewModel.onNpwpChanged("123456789012345")

        viewModel.validateAllFields()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertNull(state.companyError)
        assertNull(state.addressError)
        assertNull(state.cityError)

        assertNotNull(state.phoneError)

        // Tombol tidak boleh aktif
        assertFalse(state.isNextEnabled)
    }

    // Selected suggestion and update company name & hide suggestion
    @Test
    fun whenCompanySelectedThenNameUpdatedErrorClearedAndSuggestionHidden() = runTest {

        whenever(useCase.invoke(any()))
            .thenReturn(emptyList())

        // Arrange - Jika ada error dan suggestion visible
        viewModel.onCompanyChanged("") // trigger error
        viewModel.onCompanyChanged("PT") // biar ada state

        // Simulasi suggestion visible
        viewModel.hideSuggestions() // pastikan clean dulu
        viewModel.onCompanyChanged("PT Maju")

        // Force visible manually jika perlu
        viewModel.onCompanySelected("PT Maju Jaya")

        advanceUntilIdle()

        val state = viewModel.uiState.value

        // Assert
        assertEquals("PT Maju Jaya", state.companyName)
        assertNull(state.companyError)
        assertFalse(state.isSuggestionVisible)
    }

    // Selecting suggestion should re-evaluate button state
    @Test
    fun whenCompanySelectedAndOtherFieldsValidThenNextEnabled() = runTest {

        // Arrange - field lain valid
        viewModel.onAddressChanged("Jl Sudirman")
        viewModel.onCityChanged("Jakarta")
        viewModel.onPhoneChanged("08123456789")
        viewModel.onNpwpChanged("123456789012345")

        // Company masih kosong → tombol disabled
        viewModel.validateAllFields()
        assertFalse(viewModel.uiState.value.isNextEnabled)

        // Act - pilih suggestion
        viewModel.onCompanySelected("PT Maju Jaya")

        val state = viewModel.uiState.value

        // Assert
        assertEquals("PT Maju Jaya", state.companyName)
        assertTrue(state.isNextEnabled)
    }

    // Selecting suggestion should override previous invalid input
    @Test
    fun whenCompanyHadErrorAndSuggestionSelectedThenErrorCleared() = runTest {

        viewModel.onCompanyChanged("")
        viewModel.validateAllFields()

        assertNotNull(viewModel.uiState.value.companyError)

        viewModel.onCompanySelected("PT Maju Jaya")

        val state = viewModel.uiState.value

        assertNull(state.companyError)
        assertEquals("PT Maju Jaya", state.companyName)
    }

}