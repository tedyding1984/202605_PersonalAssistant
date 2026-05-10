package com.myassistant.domain.repository

import com.myassistant.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun getRecentContacts(days: Int): Flow<List<Contact>>
    fun getAllContacts(): Flow<List<Contact>>
    fun getContactsByCompany(companyId: String): Flow<List<Contact>>
    suspend fun getContactById(id: String): Contact?
    suspend fun insertContact(contact: Contact)
    suspend fun updateContact(contact: Contact)
    suspend fun deleteContact(contactId: String)
}
