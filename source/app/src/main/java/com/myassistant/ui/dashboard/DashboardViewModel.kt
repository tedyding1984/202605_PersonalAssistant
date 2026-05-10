package com.myassistant.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myassistant.domain.repository.ContactRepository
import com.myassistant.domain.repository.ProjectRepository
import com.myassistant.domain.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val projectRepository: ProjectRepository,
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // 获取今日日期范围
                val (startOfDay, endOfDay) = getTodayRange()
                val (now, soon) = getUpcomingRange()

                // 并行加载数据
                combine(
                    todoRepository.getTodosForToday(startOfDay, endOfDay),
                    projectRepository.getUpcomingProjects(now, soon),
                    contactRepository.getRecentContacts(7) // 最近7天
                ) { todayTodos, upcomingProjects, recentContacts ->
                    DashboardUiState(
                        todayTodos = todayTodos,
                        upcomingProjects = upcomingProjects,
                        recentContacts = recentContacts,
                        isLoading = false
                    )
                }.catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun toggleTodoComplete(todoId: String, isCompleted: Boolean) {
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
        val startOfDay = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis

        return startOfDay to endOfDay
    }

    private fun getUpcomingRange(): Pair<Long, Long> {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, 7)
        val soon = calendar.timeInMillis
        return now to soon
    }
}