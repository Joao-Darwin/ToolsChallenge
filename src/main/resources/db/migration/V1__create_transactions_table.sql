CREATE TABLE transactions (
    id VARCHAR(50) NOT NULL,
    card VARCHAR(30) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    transaction_date TIMESTAMP NOT NULL,
    establishment VARCHAR(150) NOT NULL,
    nsu VARCHAR(20),
    authorization_code VARCHAR(20),
    status VARCHAR(20) NOT NULL,
    payment_type VARCHAR(30) NOT NULL,
    installments INTEGER NOT NULL,

    CONSTRAINT pk_transactions PRIMARY KEY (id),

    CONSTRAINT chk_transactions_amount
      CHECK (amount > 0),

    CONSTRAINT chk_transactions_installments
      CHECK (installments >= 1),

    CONSTRAINT chk_transactions_status
      CHECK (status IN ('AUTHORIZED', 'DENIED', 'CANCELED')),

    CONSTRAINT chk_transactions_payment_type
      CHECK (payment_type IN (
                              'ONE_TIME',
                              'MERCHANT_INSTALLMENTS',
                              'ISSUER_INSTALLMENTS'
          ))
);