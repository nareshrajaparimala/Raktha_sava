package com.raktaseva.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: UserRole = UserRole.DONOR,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
enum class UserRole {
    DONOR, HOSPITAL, ADMIN
}
