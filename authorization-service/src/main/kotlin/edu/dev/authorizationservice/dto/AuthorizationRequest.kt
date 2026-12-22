package edu.dev.authorizationservice.dto

import java.math.BigDecimal
import java.util.UUID

data class AuthorizationRequest(

    val transactionId: UUID,
    val cardId: UUID,
    val amount: BigDecimal,
    val currency: String,
    val type: String,
    val installments: Int
)
