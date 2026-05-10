package com.myassistant.data.remote

import com.google.gson.annotations.SerializedName

/**
 * 同步请求模型
 */
data class SyncRequest(
    @SerializedName("last_sync_time")
    val lastSyncTime: Long,
    @SerializedName("companies")
    val companies: List<CompanySyncData> = emptyList(),
    @SerializedName("contacts")
    val contacts: List<ContactSyncData> = emptyList(),
    @SerializedName("todos")
    val todos: List<TodoSyncData> = emptyList(),
    @SerializedName("projects")
    val projects: List<ProjectSyncData> = emptyList()
)

/**
 * 同步响应模型
 */
data class SyncResponse(
    @SerializedName("sync_time")
    val syncTime: Long,
    @SerializedName("companies")
    val companies: List<CompanySyncData> = emptyList(),
    @SerializedName("contacts")
    val contacts: List<ContactSyncData> = emptyList(),
    @SerializedName("todos")
    val todos: List<TodoSyncData> = emptyList(),
    @SerializedName("projects")
    val projects: List<ProjectSyncData> = emptyList()
)

/**
 * 公司同步数据
 */
data class CompanySyncData(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("phone")
    val phone: String = "",
    @SerializedName("address")
    val address: String = "",
    @SerializedName("industry")
    val industry: String = "",
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long,
    @SerializedName("deleted")
    val deleted: Boolean = false
)

/**
 * 联系人同步数据
 */
data class ContactSyncData(
    @SerializedName("id")
    val id: String,
    @SerializedName("company_id")
    val companyId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("phone")
    val phone: String = "",
    @SerializedName("email")
    val email: String = "",
    @SerializedName("position")
    val position: String = "",
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("is_primary")
    val isPrimary: Boolean = false,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long,
    @SerializedName("deleted")
    val deleted: Boolean = false
)

/**
 * 待办同步数据
 */
data class TodoSyncData(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String = "",
    @SerializedName("due_date")
    val dueDate: Long? = null,
    @SerializedName("priority")
    val priority: String = "MEDIUM",
    @SerializedName("company_id")
    val companyId: String? = null,
    @SerializedName("project_id")
    val projectId: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean = false,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long,
    @SerializedName("deleted")
    val deleted: Boolean = false
)

/**
 * 项目同步数据
 */
data class ProjectSyncData(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String = "",
    @SerializedName("start_date")
    val startDate: Long? = null,
    @SerializedName("due_date")
    val dueDate: Long? = null,
    @SerializedName("status")
    val status: String = "ACTIVE",
    @SerializedName("company_id")
    val companyId: String? = null,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long,
    @SerializedName("deleted")
    val deleted: Boolean = false
)
