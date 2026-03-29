CREATE TABLE conversations (
    id UUID PRIMARY KEY,
    user_one_id UUID NOT NULL,
    user_two_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT fk_conversations_user_one FOREIGN KEY (user_one_id) REFERENCES users (id),
    CONSTRAINT fk_conversations_user_two FOREIGN KEY (user_two_id) REFERENCES users (id),
    CONSTRAINT uq_conversations_users UNIQUE (user_one_id, user_two_id)
);

CREATE INDEX idx_conversations_user_one_id ON conversations (user_one_id);
CREATE INDEX idx_conversations_user_two_id ON conversations (user_two_id);
