package com.myassistant.domain.repository

import com.myassistant.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getTodosForToday(startOfDay: Long, endOfDay: Long): Flow<List<Todo>>
    fun getAllTodos(): Flow<List<Todo>>
    fun getActiveTodos(): Flow<List<Todo>>
    fun getCompletedTodos(): Flow<List<Todo>>
    fun getUpcomingTodos(now: Long, soon: Long): Flow<List<Todo>>
    suspend fun getTodoById(id: String): Todo?
    suspend fun updateTodoStatus(todoId: String, isCompleted: Boolean)
    suspend fun insertTodo(todo: Todo)
    suspend fun updateTodo(todo: Todo)
    suspend fun deleteTodo(todoId: String)
}
