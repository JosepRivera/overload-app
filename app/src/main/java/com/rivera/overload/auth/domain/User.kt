package com.rivera.overload.auth.domain

/**
 * El usuario tal como lo entiende la app.
 *
 * Sin anotaciones de serializacion a proposito: es un modelo de dominio,
 * no sabe que existe JSON ni una API. Si el backend renombra un campo,
 * se ajusta el mapper y esta clase (y toda la UI) queda intacta.
 */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val isActive: Boolean,
    val emailVerified: Boolean,
)
