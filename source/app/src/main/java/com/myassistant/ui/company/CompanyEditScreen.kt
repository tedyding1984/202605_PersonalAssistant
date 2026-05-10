package com.myassistant.ui.company

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.myassistant.domain.model.Company

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyEditScreen(
    companyId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: CompanyEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = companyId != null

    LaunchedEffect(companyId) {
        if (companyId != null) {
            viewModel.loadCompany(companyId)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "编辑公司" else "添加公司") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("公司名称 *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.phone,
                onValueChange = { viewModel.updatePhone(it) },
                label = { Text("电话") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.address,
                onValueChange = { viewModel.updateAddress(it) },
                label = { Text("地址") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.industry,
                onValueChange = { viewModel.updateIndustry(it) },
                label = { Text("行业") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.updateNotes(it) },
                label = { Text("备注") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.name.isNotBlank()
            ) {
                Text("保存")
            }
        }
    }
}

data class CompanyEditUiState(
    val id: String? = null,
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val industry: String = "",
    val notes: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CompanyEditViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyEditUiState())
    val uiState: StateFlow<CompanyEditUiState> = _uiState.asStateFlow()

    fun loadCompany(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val company = companyRepository.getCompanyById(id)
            if (company != null) {
                _uiState.update {
                    it.copy(
                        id = company.id,
                        name = company.name,
                        phone = company.phone,
                        address = company.address,
                        industry = company.industry,
                        notes = company.notes,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateName(name: String) = _uiState.update { it.copy(name = name) }
    fun updatePhone(phone: String) = _uiState.update { it.copy(phone = phone) }
    fun updateAddress(address: String) = _uiState.update { it.copy(address = address) }
    fun updateIndustry(industry: String) = _uiState.update { it.copy(industry = industry) }
    fun updateNotes(notes: String) = _uiState.update { it.copy(notes = notes) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) return

        viewModelScope.launch {
            val company = Company(
                id = state.id ?: "",
                name = state.name,
                phone = state.phone,
                address = state.address,
                industry = state.industry,
                notes = state.notes
            )
            if (state.id != null) {
                companyRepository.updateCompany(company)
            } else {
                companyRepository.insertCompany(company)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
