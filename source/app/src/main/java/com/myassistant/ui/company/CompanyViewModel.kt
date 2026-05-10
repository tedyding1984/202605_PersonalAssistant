package com.myassistant.ui.company

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myassistant.domain.model.Company
import com.myassistant.domain.repository.CompanyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanyListUiState(
    val companies: List<Company> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CompanyViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyListUiState())
    val uiState: StateFlow<CompanyListUiState> = _uiState.asStateFlow()

    init {
        loadCompanies()
    }

    fun loadCompanies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            companyRepository.getAllCompanies()
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { companies ->
                    _uiState.update { it.copy(companies = companies, isLoading = false) }
                }
        }
    }

    fun deleteCompany(company: Company) {
        viewModelScope.launch {
            companyRepository.deleteCompany(company)
        }
    }
}
