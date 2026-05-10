package com.myassistant.data.repository

import com.myassistant.data.local.dao.CompanyDao
import com.myassistant.data.local.entity.CompanyEntity
import com.myassistant.domain.model.Company
import com.myassistant.domain.repository.CompanyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CompanyRepositoryImpl @Inject constructor(
    private val companyDao: CompanyDao
) : CompanyRepository {

    override fun getAllCompanies(): Flow<List<Company>> {
        return companyDao.getAllCompanies().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getCompanyById(id: String): Company? {
        return companyDao.getCompanyById(id)?.toDomain()
    }

    override suspend fun insertCompany(company: Company) {
        companyDao.insertCompany(company.toEntity())
    }

    override suspend fun updateCompany(company: Company) {
        companyDao.updateCompany(company.toEntity())
    }

    override suspend fun deleteCompany(company: Company) {
        companyDao.deleteCompany(company.toEntity())
    }
}

private fun CompanyEntity.toDomain() = Company(
    id = id,
    name = name,
    phone = phone,
    address = address,
    industry = industry,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun Company.toEntity() = CompanyEntity(
    id = id,
    name = name,
    phone = phone,
    address = address,
    industry = industry,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
