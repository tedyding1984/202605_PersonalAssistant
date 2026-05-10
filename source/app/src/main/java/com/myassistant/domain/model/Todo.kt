package com.myassistant.domain.model

data class Todo(
    val id: String,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: String = "NORMAL", // HIGH, MEDIUM, NORMAL
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)