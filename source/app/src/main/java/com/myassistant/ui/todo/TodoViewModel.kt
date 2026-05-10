package com.myassistant.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myassistant.domain.model.Todo
import com.myassistant.domain.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class TodoListUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoListUiState())
    val uiState: StateFlow<TodoListUiState> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow(TodoFilter.ALL)

    init {
        loadTodos()
    }

    fun setFilter(filter: TodoFilter) {
        _filter.value = filter
        loadTodos()
    }

    private fun loadTodos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val flow = when (_filter.value) {
                TodoFilter.ALL -> todoRepository.getAllTodos()
                TodoFilter.TODAY -> {
                    val (start, end) = getTodayRange()
                    todoRepository.getTodosForToday(start, end)
                }
                TodoFilter.UPCOMING -> {
                    val (now, soon) = getUpcomingRange()
                    todoRepository.getUpcomingTodos(now, soon)
                }
                TodoFilter.COMPLETED -> todoRepository.getCompletedTodos()
            }
            flow.catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { todos -> _uiState.update { it.copy(todos = todos, isLoading = false) } }
        }
    }

    fun toggleComplete(todoId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            todoRepository.updateTodoStatus(todoId, isCompleted)
        }
    }

    private fun getTodayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return start to calendar.timeInMillis
    }

    private fun getUpcomingRange(): Pair<Long, Long> {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, 7)
        return now to calendar.timeInMillis
    }
}
