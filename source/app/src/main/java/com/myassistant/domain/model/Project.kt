package com.myassistant.domain.model

data class Project(
    val id: String,
    val name: String,
    val description: String = "",
    val status: String = "IN_PROGRESS", // IN_PROGRESS, COMPLETED, ON_HOLD
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)