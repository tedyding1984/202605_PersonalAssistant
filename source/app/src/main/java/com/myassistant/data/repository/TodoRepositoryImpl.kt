package com.myassistant.data.repository

import com.myassistant.data.local.dao.TodoDao
import com.myassistant.data.local.entity.TodoEntity
import com.myassistant.domain.model.Todo
import com.myassistant.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getTodosForToday(startOfDay: Long, endOfDay: Long): Flow<List<Todo>> {
        return todoDao.getTodosForToday(startOfDay, endOfDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllTodos(): Flow<List<Todo>> {
        return todoDao.getAllTodos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveTodos(): Flow<List<Todo>> {
        return todoDao.getActiveTodos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCompletedTodos(): Flow<List<Todo>> {
        return todoDao.getCompletedTodos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getUpcomingTodos(now: Long, soon: Long): Flow<List<Todo>> {
        return todoDao.getUpcomingTodos(now, soon).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTodoById(id: String): Todo? {
        return todoDao.getTodoById(id)?.toDomain()
    }

    override suspend fun updateTodoStatus(todoId: String, isCompleted: Boolean) {
        todoDao.updateTodoStatus(todoId, isCompleted)
    }

    override suspend fun insertTodo(todo: Todo) {
        todoDao.insertTodo(todo.toEntity())
    }

    override suspend fun updateTodo(todo: Todo) {
        todoDao.updateTodo(todo.toEntity())
    }

    override suspend fun deleteTodo(todoId: String) {
        todoDao.deleteTodoById(todoId)
    }
}

private fun TodoEntity.toDomain() = Todo(
    id = id,
    title = title,
    description = description,
    dueDate = dueDate,
    priority = priority,
    companyId = companyId,
    projectId = projectId,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun Todo.toEntity() = TodoEntity(
    id = id,
    title = title,
    description = description,
    dueDate = dueDate,
    priority = priority,
    companyId = companyId,
    projectId = projectId,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt
)
