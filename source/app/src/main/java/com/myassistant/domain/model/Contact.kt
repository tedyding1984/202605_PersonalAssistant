package com.myassistant.domain.model

data class Contact(
    val id: String,
    val name: String,
    val position: String = "",
    val company: String = "",
    val phone: String = "",
    val email: String = "",
    val lastContactDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)