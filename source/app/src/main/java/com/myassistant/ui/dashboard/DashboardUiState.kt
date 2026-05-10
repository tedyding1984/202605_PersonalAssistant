package com.myassistant.ui.dashboard

import com.myassistant.domain.model.Contact
import com.myassistant.domain.model.Project
import com.myassistant.domain.model.Todo

data class DashboardUiState(
    val todayTodos: List<Todo> = emptyList(),
    val upcomingProjects: List<Project> = emptyList(),
    val recentContacts: List<Contact> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)