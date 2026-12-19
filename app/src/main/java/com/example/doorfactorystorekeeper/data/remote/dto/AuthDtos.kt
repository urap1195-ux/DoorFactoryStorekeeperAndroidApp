@file:OptIn(InternalSerializationApi::class)

package com.example.doorfactorystorekeeper.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val expiresAt: String,
    val accountId: Int,
    val username: String,
    val roleName: String,
    val employeeId: Int,
    val employeeFullName: String
)