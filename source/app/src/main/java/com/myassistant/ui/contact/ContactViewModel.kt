package com.myassistant.ui.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myassistant.domain.model.Contact
import com.myassistant.domain.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContactListUiState(
    val contacts: List<Contact> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactListUiState())
    val uiState: StateFlow<ContactListUiState> = _uiState.asStateFlow()

    fun loadAllContacts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            contactRepository.getAllContacts()
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { contacts ->
                    _uiState.update { it.copy(contacts = contacts, isLoading = false) }
                }
        }
    }

    fun loadContactsByCompany(companyId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            contactRepository.getContactsByCompany(companyId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { contacts ->
                    _uiState.update { it.copy(contacts = contacts, isLoading = false) }
                }
        }
    }
}
