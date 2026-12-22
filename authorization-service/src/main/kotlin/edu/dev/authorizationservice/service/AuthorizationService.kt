package edu.dev.authorizationservice.service

import edu.dev.authorizationservice.dto.AuthorizationRequest
import edu.dev.authorizationservice.dto.AuthorizationResult
import edu.dev.authorizationservice.model.Authorization
import edu.dev.authorizationservice.repository.AuthorizationRepository
import edu.dev.authorizationservice.repository.CardRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class AuthorizationService(
    private val cardRepository: CardRepository,
    private val authorizationRepository: AuthorizationRepository
) {

    @Transactional
    fun authorize(request: AuthorizationRequest): AuthorizationResult {

        val existing = authorizationRepository
            .findById(request.transactionId)
            .orElse(null)

        if (existing != null) {
            return AuthorizationResult(
                transactionId = existing.transactionId,
                status = existing.status,
                reason = existing.reason
            )
        }

        val result = processAuthorization(request)

        authorizationRepository.save(
            Authorization(
                transactionId = result.transactionId,
                status = result.status,
                reason = result.reason
            )
        )

        return result
    }

    private fun processAuthorization(
        request: AuthorizationRequest
    ): AuthorizationResult {

        val card = cardRepository.findById(request.cardId)
            .orElse(null)
            ?: return decline(request, "CARD_NOT_FOUND")

        if (!card.active) {
            return decline(request, "CARD_BLOCKED")
        }

        if (request.currency != "BRL") {
            return decline(request, "UNSUPPORTED_CURRENCY")
        }

        if (request.amount <= BigDecimal.ZERO) {
            return decline(request, "INVALID_AMOUNT")
        }

        if (request.type !in listOf("CREDIT", "DEBIT")) {
            return decline(request, "INVALID_TYPE")
        }

        if (request.installments !in 1..12) {
            return decline(request, "INVALID_INSTALLMENTS")
        }

        if (request.type == "DEBIT" && request.installments != 1) {
            return decline(request, "INVALID_INSTALLMENTS")
        }

        if (!card.hasAvailableLimit(request.amount)) {
            return decline(request, "INSUFFICIENT_LIMIT")
        }

        card.consumeLimit(request.amount)

        cardRepository.save(card)

        return AuthorizationResult(
            transactionId = request.transactionId,
            status = "APPROVED"
        )
    }

    private fun decline(
        request: AuthorizationRequest,
        reason: String
    ): AuthorizationResult {

        return AuthorizationResult(
            transactionId = request.transactionId,
            status = "DECLINED",
            reason = reason
        )
    }
}