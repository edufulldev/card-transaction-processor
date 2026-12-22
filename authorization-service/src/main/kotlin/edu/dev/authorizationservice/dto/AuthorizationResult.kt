package edu.dev.authorizationservice.dto

import java.util.UUID

data class AuthorizationResult(

    val transactionId: UUID,
    val status: String,
    val reason: String? = null

)
