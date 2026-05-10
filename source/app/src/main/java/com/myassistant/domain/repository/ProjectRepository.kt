package com.myassistant.domain.repository

import com.myassistant.domain.model.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getUpcomingProjects(startTime: Long, endTime: Long): Flow<List<Project>>
    fun getAllProjects(): Flow<List<Project>>
    fun getProjectsByStatus(status: String): Flow<List<Project>>
    suspend fun getProjectById(id: String): Project?
    suspend fun insertProject(project: Project)
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(project: Project)
}
