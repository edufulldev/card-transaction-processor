package edu.dev.authorizationservice.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "authorizations", schema = "authorization")
class Authorization(

    @Id
    @Column(name = "transaction_id")
    val transactionId: UUID,

    @Column(nullable = false, length = 20)
    val status: String,

    @Column(length = 255)
    val reason: String? = null
)