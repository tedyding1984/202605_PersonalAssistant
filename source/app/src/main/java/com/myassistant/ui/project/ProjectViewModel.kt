package com.myassistant.ui.project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myassistant.domain.model.Project
import com.myassistant.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectListUiState(
    val projects: List<Project> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectListUiState())
    val uiState: StateFlow<ProjectListUiState> = _uiState.asStateFlow()

    init {
        loadProjects()
    }

    fun loadProjects() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            projectRepository.getAllProjects()
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { projects ->
                    _uiState.update { it.copy(projects = projects, isLoading = false) }
                }
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            projectRepository.deleteProject(project)
        }
    }
}
