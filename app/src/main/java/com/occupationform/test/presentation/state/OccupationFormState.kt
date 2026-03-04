package com.occupationform.test.presentation.state

import com.occupationform.test.domain.model.CompanySuggestion

data class OccupationFormState(
    val companyName: String = "",
    val address: String = "",
    val city: String = "",
    val phone: String = "",
    val npwp: String = "",

    val companyError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val phoneError: String? = null,
    val npwpError: String? = null,

    val suggestions: List<CompanySuggestion> = emptyList(),
    val isSuggestionVisible: Boolean = false,

    val isNextEnabled: Boolean = false
)