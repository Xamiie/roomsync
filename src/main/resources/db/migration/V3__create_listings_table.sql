CREATE TABLE listings (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    title VARCHAR(120) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(2000) NOT NULL,
    price_per_month BIGINT NOT NULL,
    security_deposit BIGINT,
    bills_included BOOLEAN NOT NULL DEFAULT FALSE,
    address VARCHAR(255) NOT NULL,
    nearest_landmark VARCHAR(200),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country_name VARCHAR(255) NOT NULL,
    country_code VARCHAR(10) NOT NULL,
    currency_code VARCHAR(10) NOT NULL,
    currency_symbol VARCHAR(10) NOT NULL,
    location_lat DOUBLE PRECISION,
    location_lon DOUBLE PRECISION,
    listing_status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    room_type VARCHAR(50) NOT NULL,
    bathroom_type VARCHAR(50) NOT NULL,
    furnished BOOLEAN NOT NULL DEFAULT FALSE,
    parking_available BOOLEAN NOT NULL DEFAULT FALSE,
    minimum_stay_months INTEGER,
    max_occupants INTEGER NOT NULL DEFAULT 1,
    available_from TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE,
    view_count INTEGER NOT NULL DEFAULT 0,
    boost_count INTEGER NOT NULL DEFAULT 0,
    boosted_until TIMESTAMP WITH TIME ZONE,
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL,
    CONSTRAINT fk_listings_users FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE UNIQUE INDEX idx_listings_slug ON listings (slug);
CREATE INDEX idx_listings_user_id ON listings (user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_status ON listings (listing_status) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_room_type ON listings (room_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_city ON listings (city) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_state ON listings (state) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_country_code ON listings (country_code) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_available_from ON listings (available_from) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_expires_at ON listings (expires_at) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_boosted_until ON listings (boosted_until) WHERE deleted_at IS NULL;
CREATE INDEX idx_listings_price_per_month ON listings (price_per_month) WHERE deleted_at IS NULL;
