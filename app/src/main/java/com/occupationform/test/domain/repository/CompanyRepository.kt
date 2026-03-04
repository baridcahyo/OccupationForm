package com.occupationform.test.domain.repository

import com.occupationform.test.domain.model.CompanySuggestion

interface CompanyRepository {
    suspend fun getSuggestions(query: String): List<CompanySuggestion>
}