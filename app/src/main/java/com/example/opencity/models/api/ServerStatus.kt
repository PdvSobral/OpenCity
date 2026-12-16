package com.example.opencity.models.api

import kotlinx.serialization.Serializable

@Suppress("PropertyName")
@Serializable
data class ServerStatus (
    val status: String,
    val version: Float,
    val anonymous_allowed: Boolean,
    val rsa_enabled: Boolean
)
