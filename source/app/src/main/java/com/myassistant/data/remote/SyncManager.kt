package com.myassistant.data.remote

import android.content.Context
import android.content.SharedPreferences
import com.myassistant.data.local.dao.CompanyDao
import com.myassistant.data.local.dao.ContactDao
import com.myassistant.data.local.dao.ProjectDao
import com.myassistant.data.local.dao.TodoDao
import com.myassistant.data.local.entity.CompanyEntity
import com.myassistant.data.local.entity.ContactEntity
import com.myassistant.data.local.entity.ProjectEntity
import com.myassistant.data.local.entity.TodoEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: ApiService,
    private val companyDao: CompanyDao,
    private val contactDao: ContactDao,
    private val todoDao: TodoDao,
    private val projectDao: ProjectDao
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_SYNC_TIME = "last_sync_time"
        private const val KEY_SYNC_ENABLED = "sync_enabled"
        // TODO: 替换为实际服务器地址
        private const val BASE_URL = "https://your-server.com/"
    }

    val isSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_SYNC_ENABLED, false)

    val lastSyncTime: Long
        get() = prefs.getLong(KEY_LAST_SYNC_TIME, 0)

    fun setSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SYNC_ENABLED, enabled).apply()
    }

    suspend fun sync(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!isSyncEnabled) {
                return@withContext Result.failure(Exception("同步未启用"))
            }

            val lastSync = lastSyncTime

            // 1. 收集本地更改
            val localCompanies = companyDao.getAllCompanies().first()
                .filter { it.updatedAt > lastSync }
                .map { it.toSyncData() }

            val localContacts = contactDao.getAllContacts().first()
                .filter { it.updatedAt > lastSync }
                .map { it.toSyncData() }

            val localTodos = todoDao.getAllTodos().first()
                .filter { it.updatedAt > lastSync }
                .map { it.toSyncData() }

            val localProjects = projectDao.getAllProjects().first()
                .filter { it.updatedAt > lastSync }
                .map { it.toSyncData() }

            // 2. 发送同步请求
            val request = SyncRequest(
                lastSyncTime = lastSync,
                companies = localCompanies,
                contacts = localContacts,
                todos = localTodos,
                projects = localProjects
            )

            val response = apiService.sync(request)

            if (response.isSuccessful) {
                val syncResponse = response.body() ?: return@withContext Result.failure(Exception("空响应"))

                // 3. 应用服务器更改到本地
                syncResponse.companies.forEach { applyCompany(it) }
                syncResponse.contacts.forEach { applyContact(it) }
                syncResponse.todos.forEach { applyTodo(it) }
                syncResponse.projects.forEach { applyProject(it) }

                // 4. 更新同步时间
                prefs.edit().putLong(KEY_LAST_SYNC_TIME, syncResponse.syncTime).apply()

                Result.success(Unit)
            } else {
                Result.failure(Exception("同步失败: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun applyCompany(data: CompanySyncData) {
        if (data.deleted) {
            companyDao.deleteCompanyById(data.id)
        } else {
            companyDao.insertCompany(data.toEntity())
        }
    }

    private suspend fun applyContact(data: ContactSyncData) {
        if (data.deleted) {
            contactDao.deleteContactById(data.id)
        } else {
            contactDao.insertContact(data.toEntity())
        }
    }

    private suspend fun applyTodo(data: TodoSyncData) {
        if (data.deleted) {
            todoDao.deleteTodoById(data.id)
        } else {
            todoDao.insertTodo(data.toEntity())
        }
    }

    private suspend fun applyProject(data: ProjectSyncData) {
        if (data.deleted) {
            projectDao.deleteProjectById(data.id)
        } else {
            projectDao.insertProject(data.toEntity())
        }
    }

    // Extension functions for mapping
    private fun CompanyEntity.toSyncData() = CompanySyncData(
        id = id, name = name, phone = phone, address = address,
        industry = industry, notes = notes, createdAt = createdAt, updatedAt = updatedAt
    )

    private fun CompanySyncData.toEntity() = CompanyEntity(
        id = id, name = name, phone = phone, address = address,
        industry = industry, notes = notes, createdAt = createdAt, updatedAt = updatedAt
    )

    private fun ContactEntity.toSyncData() = ContactSyncData(
        id = id, companyId = companyId, name = name, phone = phone, email = email,
        position = position, notes = notes, isPrimary = isPrimary,
        createdAt = createdAt, updatedAt = updatedAt
    )

    private fun ContactSyncData.toEntity() = ContactEntity(
        id = id, companyId = companyId, name = name, phone = phone, email = email,
        position = position, notes = notes, isPrimary = isPrimary,
        createdAt = createdAt, updatedAt = updatedAt
    )

    private fun TodoEntity.toSyncData() = TodoSyncData(
        id = id, title = title, description = description, dueDate = dueDate,
        priority = priority, companyId = companyId, projectId = projectId,
        isCompleted = isCompleted, createdAt = createdAt, updatedAt = updatedAt
    )

    private fun TodoSyncData.toEntity() = TodoEntity(
        id = id, title = title, description = description, dueDate = dueDate,
        priority = priority, companyId = companyId, projectId = projectId,
        isCompleted = isCompleted, createdAt = createdAt, updatedAt = updatedAt
    )

    private fun ProjectEntity.toSyncData() = ProjectSyncData(
        id = id, name = name, description = description, startDate = startDate,
        dueDate = dueDate, status = status, companyId = companyId,
        createdAt = createdAt, updatedAt = updatedAt
    )

    private fun ProjectSyncData.toEntity() = ProjectEntity(
        id = id, name = name, description = description, startDate = startDate,
        dueDate = dueDate, status = status, companyId = companyId,
        createdAt = createdAt, updatedAt = updatedAt
    )
}
