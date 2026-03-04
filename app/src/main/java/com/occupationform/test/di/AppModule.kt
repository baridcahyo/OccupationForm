package com.occupationform.test.di

import android.content.Context
import com.occupationform.test.data.datasource.CompanyDataSource
import com.occupationform.test.data.repository.CompanyRepositoryImpl
import com.occupationform.test.domain.repository.CompanyRepository
import com.occupationform.test.domain.usecase.GetCompanySuggestionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCompanyDataSource(
        @ApplicationContext context: Context
    ): CompanyDataSource {
        return CompanyDataSource(context)
    }

    @Provides
    @Singleton
    fun provideCompanyRepository(
        dataSource: CompanyDataSource
    ): CompanyRepository {
        return CompanyRepositoryImpl(dataSource)
    }

    @Provides
    @Singleton
    fun provideGetCompanySuggestionsUseCase(
        repository: CompanyRepository
    ): GetCompanySuggestionsUseCase {
        return GetCompanySuggestionsUseCase(repository)
    }

}