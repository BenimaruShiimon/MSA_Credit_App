CREATE TABLE loan_applications
(
    id                BIGSERIAL PRIMARY KEY,
    amount            NUMERIC(19, 2) NOT NULL,
    term_months       INTEGER        NOT NULL,
    income            NUMERIC(19, 2) NOT NULL,
    current_debt_load NUMERIC(19, 2) NOT NULL,
    credit_score      INTEGER        NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'IN_PROGRESS',
    created_at        TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE INDEX idx_loan_applications_status ON loan_applications (status);