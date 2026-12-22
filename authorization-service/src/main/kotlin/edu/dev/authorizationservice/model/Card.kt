package edu.dev.authorizationservice.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.UUID

@Entity
@Table(name = "cards", schema = "authorization")
class Card(

    @Id
    val id: UUID,

    @Column(name = "holder_name", nullable = false, length = 150)
    val holderName: String,

    @Column(name = "available_limit", nullable = false,
        precision = 19, scale = 2)
    var availableLimit: BigDecimal,

    @Column(nullable = false)
    var active: Boolean,

    @Version
    var version: Long = 0
) {

    fun hasAvailableLimit(amount: BigDecimal): Boolean {
        return availableLimit >= amount
    }

    fun consumeLimit(amount: BigDecimal) {
        require(amount > BigDecimal.ZERO)
        require(active)
        require(hasAvailableLimit(amount))

        availableLimit = availableLimit.subtract(amount)
    }
}