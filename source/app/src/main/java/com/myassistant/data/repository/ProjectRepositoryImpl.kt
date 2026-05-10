package com.myassistant.data.repository

import com.myassistant.data.local.dao.ProjectDao
import com.myassistant.data.local.entity.ProjectEntity
import com.myassistant.domain.model.Project
import com.myassistant.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao
) : ProjectRepository {

    override fun getUpcomingProjects(startTime: Long, endTime: Long): Flow<List<Project>> {
        return projectDao.getUpcomingProjects(startTime, endTime).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllProjects(): Flow<List<Project>> {
        return projectDao.getAllProjects().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getProjectsByStatus(status: String): Flow<List<Project>> {
        return projectDao.getProjectsByStatus(status).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getProjectById(id: String): Project? {
        return projectDao.getProjectById(id)?.toDomain()
    }

    override suspend fun insertProject(project: Project) {
        projectDao.insertProject(project.toEntity())
    }

    override suspend fun updateProject(project: Project) {
        projectDao.updateProject(project.toEntity())
    }

    override suspend fun deleteProject(project: Project) {
        projectDao.deleteProject(project.toEntity())
    }
}

private fun ProjectEntity.toDomain() = Project(
    id = id,
    name = name,
    description = description,
    startDate = startDate,
    dueDate = dueDate,
    status = status,
    companyId = companyId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun Project.toEntity() = ProjectEntity(
    id = id,
    name = name,
    description = description,
    startDate = startDate,
    dueDate = dueDate,
    status = status,
    companyId = companyId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
