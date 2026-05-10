package com.myassistant.ui.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.myassistant.domain.model.Project

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditScreen(
    projectId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: ProjectEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = projectId != null

    LaunchedEffect(projectId) {
        if (projectId != null) {
            viewModel.loadProject(projectId)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "编辑项目" else "添加项目") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("项目名称 *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = { Text("描述") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            // 状态选择
            Text("状态", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ACTIVE" to "进行中", "COMPLETED" to "已完成", "PAUSED" to "已暂停").forEach { (status, label) ->
                    FilterChip(
                        selected = uiState.status == status,
                        onClick = { viewModel.updateStatus(status) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.name.isNotBlank()
            ) {
                Text("保存")
            }
        }
    }
}

data class ProjectEditUiState(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val startDate: Long? = null,
    val dueDate: Long? = null,
    val status: String = "ACTIVE",
    val companyId: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProjectEditViewModel @Inject constructor(
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectEditUiState())
    val uiState: StateFlow<ProjectEditUiState> = _uiState.asStateFlow()

    fun loadProject(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val project = projectRepository.getProjectById(id)
            if (project != null) {
                _uiState.update {
                    it.copy(
                        id = project.id,
                        name = project.name,
                        description = project.description,
                        startDate = project.startDate,
                        dueDate = project.dueDate,
                        status = project.status,
                        companyId = project.companyId,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateName(name: String) = _uiState.update { it.copy(name = name) }
    fun updateDescription(description: String) = _uiState.update { it.copy(description = description) }
    fun updateStatus(status: String) = _uiState.update { it.copy(status = status) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) return

        viewModelScope.launch {
            val project = Project(
                id = state.id ?: "",
                name = state.name,
                description = state.description,
                startDate = state.startDate,
                dueDate = state.dueDate,
                status = state.status,
                companyId = state.companyId
            )
            if (state.id != null) {
                projectRepository.updateProject(project)
            } else {
                projectRepository.insertProject(project)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
