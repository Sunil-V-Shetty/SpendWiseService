CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_app_users_email UNIQUE (email)
);

CREATE TABLE expenses (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL REFERENCES app_users (id) ON DELETE CASCADE,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    category VARCHAR(32) NOT NULL,
    spent_on DATE NOT NULL,
    note VARCHAR(250),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX ix_expenses_owner_spent_on ON expenses (owner_id, spent_on DESC);

CREATE TABLE monthly_budgets (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL REFERENCES app_users (id) ON DELETE CASCADE,
    month_key VARCHAR(7) NOT NULL CHECK (month_key ~ '^[0-9]{4}-(0[1-9]|1[0-2])$'),
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_monthly_budgets_owner_month UNIQUE (owner_id, month_key)
);
