package com.occupationform.test.data.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.occupationform.test.data.model.CompanySuggestionDto

class CompanyDataSource(private val context: Context) {

    fun loadCompanies(): List<CompanySuggestionDto> {
        val json = context.assets.open("company_dummy.json")
            .bufferedReader()
            .use { it.readText() }

        val type = object : TypeToken<List<CompanySuggestionDto>>() {}.type
        return Gson().fromJson(json, type)
    }
}