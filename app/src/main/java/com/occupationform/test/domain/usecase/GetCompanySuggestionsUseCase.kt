package com.occupationform.test.domain.usecase

import com.occupationform.test.domain.repository.CompanyRepository
import javax.inject.Inject

class GetCompanySuggestionsUseCase @Inject constructor(
    private val repository: CompanyRepository
) {
    suspend operator fun invoke(query: String) =
        repository.getSuggestions(query)
}