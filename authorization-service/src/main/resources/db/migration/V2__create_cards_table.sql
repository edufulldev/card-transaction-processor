CREATE TABLE "authorization".cards (

                                       id UUID PRIMARY KEY,
                                       holder_name VARCHAR(150) NOT NULL,
                                       available_limit NUMERIC(19, 2) NOT NULL,
                                       active BOOLEAN NOT NULL DEFAULT TRUE,
                                       version BIGINT NOT NULL DEFAULT 0,

                                       CONSTRAINT ck_cards_available_limit
                                           CHECK (available_limit >= 0)
);

INSERT INTO "authorization".cards (
    id,
    holder_name,
    available_limit,
    active
) VALUES
      (
          '550e8400-e29b-41d4-a716-446655440000',
          'Test Customer',
          5000.00,
          TRUE
      ),
      (
          '550e8400-e29b-41d4-a716-446655440001',
          'Blocked Customer',
          1000.00,
          FALSE
      );