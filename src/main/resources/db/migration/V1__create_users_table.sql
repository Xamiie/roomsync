CREATE TABLE users (
    id UUID PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    date_of_birth TIMESTAMP WITH TIME ZONE,
    user_role VARCHAR(50) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    email_verified_at TIMESTAMP WITH TIME ZONE,
    phone_number VARCHAR(50),
    city VARCHAR(255),
    state VARCHAR(255),
    country_name VARCHAR(255) NOT NULL,
    country_code VARCHAR(10) NOT NULL,
    currency_code VARCHAR(10) NOT NULL,
    currency_symbol VARCHAR(10) NOT NULL,
    user_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    account_locked_until TIMESTAMP WITH TIME ZONE,
    login_failed_attempts INTEGER NOT NULL DEFAULT 0,
    last_login_at TIMESTAMP WITH TIME ZONE,
    registration_ip VARCHAR(50),
    deleted_at TIMESTAMP WITH TIME ZONE,
    bio VARCHAR(500),
    profile_image_url VARCHAR(1000),
    gender VARCHAR(50) DEFAULT 'UNKNOWN',
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_at TIMESTAMP WITH TIME ZONE,
    occupation VARCHAR(255),
    phone_number_verified_at TIMESTAMP WITH TIME ZONE,
    last_ip VARCHAR(50),
    version BIGINT NOT NULL
);

CREATE UNIQUE INDEX idx_users_email ON users (email) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_status ON users (user_status);
CREATE INDEX idx_users_country_code ON users (country_code);
CREATE INDEX idx_users_created_at ON users (created_at);
