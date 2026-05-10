package com.myassistant.data.remote

import retrofit2.Response
import retrofit2.http.*

/**
 * API 服务接口
 * TODO: 替换 BASE_URL 为实际服务器地址
 */
interface ApiService {

    @POST("api/sync")
    suspend fun sync(@Body request: SyncRequest): Response<SyncResponse>

    // Companies
    @GET("api/companies")
    suspend fun getCompanies(): Response<List<CompanySyncData>>

    @POST("api/companies")
    suspend fun createCompany(@Body company: CompanySyncData): Response<CompanySyncData>

    @PUT("api/companies/{id}")
    suspend fun updateCompany(
        @Path("id") id: String,
        @Body company: CompanySyncData
    ): Response<CompanySyncData>

    @DELETE("api/companies/{id}")
    suspend fun deleteCompany(@Path("id") id: String): Response<Unit>

    // Contacts
    @GET("api/contacts")
    suspend fun getContacts(): Response<List<ContactSyncData>>

    @POST("api/contacts")
    suspend fun createContact(@Body contact: ContactSyncData): Response<ContactSyncData>

    @PUT("api/contacts/{id}")
    suspend fun updateContact(
        @Path("id") id: String,
        @Body contact: ContactSyncData
    ): Response<ContactSyncData>

    @DELETE("api/contacts/{id}")
    suspend fun deleteContact(@Path("id") id: String): Response<Unit>

    // Todos
    @GET("api/todos")
    suspend fun getTodos(): Response<List<TodoSyncData>>

    @POST("api/todos")
    suspend fun createTodo(@Body todo: TodoSyncData): Response<TodoSyncData>

    @PUT("api/todos/{id}")
    suspend fun updateTodo(
        @Path("id") id: String,
        @Body todo: TodoSyncData
    ): Response<TodoSyncData>

    @DELETE("api/todos/{id}")
    suspend fun deleteTodo(@Path("id") id: String): Response<Unit>

    // Projects
    @GET("api/projects")
    suspend fun getProjects(): Response<List<ProjectSyncData>>

    @POST("api/projects")
    suspend fun createProject(@Body project: ProjectSyncData): Response<ProjectSyncData>

    @PUT("api/projects/{id}")
    suspend fun updateProject(
        @Path("id") id: String,
        @Body project: ProjectSyncData
    ): Response<ProjectSyncData>

    @DELETE("api/projects/{id}")
    suspend fun deleteProject(@Path("id") id: String): Response<Unit>
}
