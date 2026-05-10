package com.myassistant.data.local.dao

import androidx.room.*
import com.myassistant.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY dueDate ASC, priority DESC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isCompleted = 0 ORDER BY dueDate ASC, priority DESC")
    fun getActiveTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE dueDate >= :startOfDay AND dueDate < :endOfDay AND isCompleted = 0 ORDER BY priority DESC")
    fun getTodosForToday(startOfDay: Long, endOfDay: Long): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE dueDate > :now AND dueDate <= :soon AND isCompleted = 0 ORDER BY dueDate ASC")
    fun getUpcomingTodos(now: Long, soon: Long): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE companyId = :companyId ORDER BY updatedAt DESC")
    fun getTodosByCompany(companyId: String): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun getTodosByProject(projectId: String): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: String): TodoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity)

    @Update
    suspend fun updateTodo(todo: TodoEntity)

    @Delete
    suspend fun deleteTodo(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: String)

    @Query("UPDATE todos SET isCompleted = :isCompleted, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTodoStatus(id: String, isCompleted: Boolean, updatedAt: Long = System.currentTimeMillis())
}
