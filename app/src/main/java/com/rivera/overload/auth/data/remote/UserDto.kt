package com.rivera.overload.auth.data.remote

import com.rivera.overload.auth.domain.User
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val name: String,
    val isActive: Boolean,
    val emailVerified: Boolean,
)

/** Traduce el contrato de red al modelo de dominio. */
fun UserDto.toDomain() = User(
    id = id,
    email = email,
    name = name,
    isActive = isActive,
    emailVerified = emailVerified,
)
