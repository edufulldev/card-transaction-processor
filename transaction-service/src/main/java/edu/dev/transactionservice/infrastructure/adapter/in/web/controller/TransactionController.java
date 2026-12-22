package edu.dev.transactionservice.infrastructure.adapter.in.web.controller;

import edu.dev.transactionservice.application.port.in.CreateTransactionUseCase;
import edu.dev.transactionservice.application.port.in.FindTransactionUseCase;
import edu.dev.transactionservice.domain.model.Transaction;
import edu.dev.transactionservice.domain.valueobject.CardId;
import edu.dev.transactionservice.domain.valueobject.IdempotencyKey;
import edu.dev.transactionservice.domain.valueobject.Money;
import edu.dev.transactionservice.domain.valueobject.TransactionId;
import edu.dev.transactionservice.infrastructure.adapter.in.web.dto.request.CreateTransactionRequest;
import edu.dev.transactionservice.infrastructure.adapter.in.web.dto.response.TransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final FindTransactionUseCase findTransactionUseCase;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateTransactionRequest request
    ) {
        Transaction transaction = createTransactionUseCase.execute(
                CardId.of(request.cardId()),
                IdempotencyKey.of(idempotencyKey),
                new Money(request.amount(), request.currency()),
                request.type(),
                request.installments()
        );

        return ResponseEntity.accepted()
                .body(TransactionResponse.from(transaction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(@PathVariable UUID id) {

        return findTransactionUseCase.execute(TransactionId.of(id))
                .map(TransactionResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
