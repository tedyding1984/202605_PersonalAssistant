package com.myassistant.data.local.dao

import androidx.room.*
import com.myassistant.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY status ASC, dueDate ASC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE status = :status ORDER BY dueDate ASC")
    fun getProjectsByStatus(status: String): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE dueDate >= :startOfDay AND dueDate < :endOfDay")
    fun getProjectsDueOn(startOfDay: Long, endOfDay: Long): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE dueDate > :now AND dueDate <= :soon ORDER BY dueDate ASC")
    fun getUpcomingProjects(now: Long, soon: Long): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE companyId = :companyId ORDER BY updatedAt DESC")
    fun getProjectsByCompany(companyId: String): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)
}
