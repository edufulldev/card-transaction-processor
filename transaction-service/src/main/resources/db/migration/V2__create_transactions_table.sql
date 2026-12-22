CREATE TABLE transaction.transactions (

                                          id UUID PRIMARY KEY,
                                          card_id UUID NOT NULL,
                                          idempotency_key VARCHAR(128) NOT NULL,
                                          amount NUMERIC(19, 2) NOT NULL,
                                          currency VARCHAR(3) NOT NULL,
                                          type VARCHAR(20) NOT NULL,
                                          installments INTEGER NOT NULL,
                                          status VARCHAR(20) NOT NULL,
                                          failure_reason VARCHAR(255),
                                          created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                          CONSTRAINT uk_transactions_idempotency_key
                                              UNIQUE (idempotency_key),

                                          CONSTRAINT ck_transactions_amount
                                              CHECK (amount > 0),

                                          CONSTRAINT ck_transactions_installments
                                              CHECK (installments BETWEEN 1 AND 12),

                                          CONSTRAINT ck_transactions_type
                                              CHECK (type IN ('CREDIT', 'DEBIT')),

                                          CONSTRAINT ck_transactions_currency
                                              CHECK (currency IN ('BRL', 'USD', 'EUR')),

                                          CONSTRAINT ck_transactions_status
                                              CHECK (status IN (
                                                                'PENDING',
                                                                'PROCESSING',
                                                                'APPROVED',
                                                                'DECLINED',
                                                                'FAILED'
                                                  )),

                                          CONSTRAINT ck_transactions_debit_installments
                                              CHECK (type <> 'DEBIT' OR installments = 1)
);

CREATE INDEX idx_transactions_card_id
    ON transaction.transactions (card_id);

CREATE INDEX idx_transactions_status
    ON transaction.transactions (status);