package com.myassistant.domain.repository

import com.myassistant.domain.model.Company
import kotlinx.coroutines.flow.Flow

interface CompanyRepository {
    fun getAllCompanies(): Flow<List<Company>>
    suspend fun getCompanyById(id: String): Company?
    suspend fun insertCompany(company: Company)
    suspend fun updateCompany(company: Company)
    suspend fun deleteCompany(company: Company)
}
