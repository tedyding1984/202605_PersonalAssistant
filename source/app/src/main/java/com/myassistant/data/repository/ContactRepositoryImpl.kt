package com.myassistant.data.repository

import com.myassistant.data.local.dao.ContactDao
import com.myassistant.data.local.entity.ContactEntity
import com.myassistant.domain.model.Contact
import com.myassistant.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val contactDao: ContactDao
) : ContactRepository {

    override fun getRecentContacts(days: Int): Flow<List<Contact>> {
        return contactDao.getAllContacts().map { entities ->
            entities.take(days).map { it.toDomain() }
        }
    }

    override fun getAllContacts(): Flow<List<Contact>> {
        return contactDao.getAllContacts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getContactsByCompany(companyId: String): Flow<List<Contact>> {
        return contactDao.getContactsByCompany(companyId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getContactById(id: String): Contact? {
        return contactDao.getContactById(id)?.toDomain()
    }

    override suspend fun insertContact(contact: Contact) {
        contactDao.insertContact(contact.toEntity())
    }

    override suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact.toEntity())
    }

    override suspend fun deleteContact(contactId: String) {
        contactDao.deleteContactById(contactId)
    }
}

private fun ContactEntity.toDomain() = Contact(
    id = id,
    companyId = companyId,
    name = name,
    phone = phone,
    email = email,
    position = position,
    notes = notes,
    isPrimary = isPrimary,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun Contact.toEntity() = ContactEntity(
    id = id,
    companyId = companyId,
    name = name,
    phone = phone,
    email = email,
    position = position,
    notes = notes,
    isPrimary = isPrimary,
    createdAt = createdAt,
    updatedAt = updatedAt
)
