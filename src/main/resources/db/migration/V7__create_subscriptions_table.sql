CREATE TABLE plans (
    id UUID PRIMARY KEY,
    plan_type VARCHAR(50) NOT NULL,
    billing_cycle VARCHAR(50) NOT NULL,
    price BIGINT NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'NGN'
);

INSERT INTO plans (id, plan_type, billing_cycle, price, currency) VALUES
    (gen_random_uuid(), 'FREE', 'LIFETIME', 0, 'NGN'),
    (gen_random_uuid(), 'BASIC', 'WEEKLY', 149900, 'NGN'),
    (gen_random_uuid(), 'BASIC', 'MONTHLY', 499900, 'NGN'),
    (gen_random_uuid(), 'BASIC', 'YEARLY', 4999900, 'NGN'),
    (gen_random_uuid(), 'PRO', 'WEEKLY', 349900, 'NGN'),
    (gen_random_uuid(), 'PRO', 'MONTHLY', 1499900, 'NGN'),
    (gen_random_uuid(), 'PRO', 'YEARLY', 14999900, 'NGN');

CREATE TABLE subscriptions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    plan_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    current_period_start TIMESTAMP WITH TIME ZONE NOT NULL,
    current_period_end TIMESTAMP WITH TIME ZONE NOT NULL,
    next_billing_date TIMESTAMP WITH TIME ZONE,
    provider_subscription_id VARCHAR(255),
    provider_customer_id VARCHAR(255),
    cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT fk_subscriptions_plans FOREIGN KEY (plan_id) REFERENCES plans (id)
);

CREATE INDEX idx_subscriptions_user_id ON subscriptions (user_id);
