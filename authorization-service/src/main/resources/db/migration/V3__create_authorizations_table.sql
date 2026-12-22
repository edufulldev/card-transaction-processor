CREATE TABLE "authorization".authorizations (

                                                transaction_id UUID PRIMARY KEY,
                                                status VARCHAR(20) NOT NULL,
                                                reason VARCHAR(255)
);