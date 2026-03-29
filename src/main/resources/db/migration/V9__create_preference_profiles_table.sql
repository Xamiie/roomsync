CREATE TABLE user_preferences (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    budget_min BIGINT NOT NULL,
    budget_max BIGINT NOT NULL,
    preferred_gender VARCHAR(50) DEFAULT 'PREFER_NOT_TO_SAY',
    cleanliness VARCHAR(50) NOT NULL,
    sleep_schedule VARCHAR(50) NOT NULL,
    social_habit VARCHAR(50) NOT NULL,
    pet_tolerance VARCHAR(50) NOT NULL,
    smoking_tolerance VARCHAR(50) NOT NULL,
    visitor_tolerance VARCHAR(50) NOT NULL,
    min_preferred_age INTEGER,
    max_preferred_age INTEGER,
    preferred_state VARCHAR(100),
    preferred_city VARCHAR(100),
    version BIGINT NOT NULL,
    CONSTRAINT fk_user_preferences_users FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_user_preferences_cleanliness ON user_preferences (cleanliness);
CREATE INDEX idx_user_preferences_sleep_schedule ON user_preferences (sleep_schedule);
CREATE INDEX idx_user_preferences_preferred_state ON user_preferences (preferred_state);
