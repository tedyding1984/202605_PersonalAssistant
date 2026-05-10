package com.myassistant.ui.contact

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
import com.myassistant.domain.model.Contact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditScreen(
    contactId: String? = null,
    companyId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: ContactEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = contactId != null

    LaunchedEffect(contactId) {
        if (contactId != null) {
            viewModel.loadContact(contactId)
        } else if (companyId != null) {
            viewModel.setCompanyId(companyId)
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
                title = { Text(if (isEditing) "编辑联系人" else "添加联系人") }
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
                label = { Text("姓名 *") },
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
                value = uiState.email,
                onValueChange = { viewModel.updateEmail(it) },
                label = { Text("邮箱") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.position,
                onValueChange = { viewModel.updatePosition(it) },
                label = { Text("职位") },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("主要联系人")
                Switch(
                    checked = uiState.isPrimary,
                    onCheckedChange = { viewModel.updateIsPrimary(it) }
                )
            }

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

data class ContactEditUiState(
    val id: String? = null,
    val companyId: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val position: String = "",
    val notes: String = "",
    val isPrimary: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ContactEditViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactEditUiState())
    val uiState: StateFlow<ContactEditUiState> = _uiState.asStateFlow()

    fun loadContact(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val contact = contactRepository.getContactById(id)
            if (contact != null) {
                _uiState.update {
                    it.copy(
                        id = contact.id,
                        companyId = contact.companyId,
                        name = contact.name,
                        phone = contact.phone,
                        email = contact.email,
                        position = contact.position,
                        notes = contact.notes,
                        isPrimary = contact.isPrimary,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setCompanyId(companyId: String) {
        _uiState.update { it.copy(companyId = companyId) }
    }

    fun updateName(name: String) = _uiState.update { it.copy(name = name) }
    fun updatePhone(phone: String) = _uiState.update { it.copy(phone = phone) }
    fun updateEmail(email: String) = _uiState.update { it.copy(email = email) }
    fun updatePosition(position: String) = _uiState.update { it.copy(position = position) }
    fun updateNotes(notes: String) = _uiState.update { it.copy(notes = notes) }
    fun updateIsPrimary(isPrimary: Boolean) = _uiState.update { it.copy(isPrimary = isPrimary) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank() || state.companyId.isBlank()) return

        viewModelScope.launch {
            val contact = Contact(
                id = state.id ?: "",
                companyId = state.companyId,
                name = state.name,
                phone = state.phone,
                email = state.email,
                position = state.position,
                notes = state.notes,
                isPrimary = state.isPrimary
            )
            if (state.id != null) {
                contactRepository.updateContact(contact)
            } else {
                contactRepository.insertContact(contact)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
