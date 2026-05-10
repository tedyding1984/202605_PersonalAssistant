package com.myassistant.ui.todo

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
import com.myassistant.domain.model.Todo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoEditScreen(
    todoId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: TodoEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = todoId != null

    LaunchedEffect(todoId) {
        if (todoId != null) {
            viewModel.loadTodo(todoId)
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
                title = { Text(if (isEditing) "编辑待办" else "添加待办") }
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
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                label = { Text("标题 *") },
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

            // 优先级选择
            Text("优先级", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("HIGH", "MEDIUM", "LOW").forEach { priority ->
                    FilterChip(
                        selected = uiState.priority == priority,
                        onClick = { viewModel.updatePriority(priority) },
                        label = { Text(priority) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.title.isNotBlank()
            ) {
                Text("保存")
            }
        }
    }
}

data class TodoEditUiState(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val dueDate: Long? = null,
    val priority: String = "MEDIUM",
    val companyId: String? = null,
    val projectId: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TodoEditViewModel @Inject constructor(
    private val todoRepository: TodoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoEditUiState())
    val uiState: StateFlow<TodoEditUiState> = _uiState.asStateFlow()

    fun loadTodo(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val todo = todoRepository.getTodoById(id)
            if (todo != null) {
                _uiState.update {
                    it.copy(
                        id = todo.id,
                        title = todo.title,
                        description = todo.description,
                        dueDate = todo.dueDate,
                        priority = todo.priority,
                        companyId = todo.companyId,
                        projectId = todo.projectId,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) = _uiState.update { it.copy(title = title) }
    fun updateDescription(description: String) = _uiState.update { it.copy(description = description) }
    fun updatePriority(priority: String) = _uiState.update { it.copy(priority = priority) }

    fun save() {
        val state = _uiState.value
        if (state.title.isBlank()) return

        viewModelScope.launch {
            val todo = Todo(
                id = state.id ?: "",
                title = state.title,
                description = state.description,
                dueDate = state.dueDate,
                priority = state.priority,
                companyId = state.companyId,
                projectId = state.projectId
            )
            if (state.id != null) {
                todoRepository.updateTodo(todo)
            } else {
                todoRepository.insertTodo(todo)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
