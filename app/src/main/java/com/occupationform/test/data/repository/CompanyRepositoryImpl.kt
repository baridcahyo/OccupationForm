package com.occupationform.test.data.repository

import com.occupationform.test.data.datasource.CompanyDataSource
import com.occupationform.test.domain.model.CompanySuggestion
import com.occupationform.test.domain.repository.CompanyRepository
import javax.inject.Inject

class CompanyRepositoryImpl @Inject constructor(
    private val dataSource: CompanyDataSource
) : CompanyRepository {

    override suspend fun getSuggestions(query: String): List<CompanySuggestion> {
        return dataSource.loadCompanies()
            .filter { it.name.contains(query, ignoreCase = true) }
            .map { CompanySuggestion(it.name) }
    }
}