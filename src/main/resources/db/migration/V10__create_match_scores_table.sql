CREATE TABLE match_scores (
    id UUID PRIMARY KEY,
    seeker_id UUID NOT NULL,
    candidate_id UUID NOT NULL,
    score DECIMAL(5,4) NOT NULL,
    computed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_match_scores_seeker FOREIGN KEY (seeker_id) REFERENCES users (id),
    CONSTRAINT fk_match_scores_candidate FOREIGN KEY (candidate_id) REFERENCES users (id),
    CONSTRAINT uq_match_scores_pair UNIQUE (seeker_id, candidate_id)
);

CREATE INDEX idx_match_scores_seeker_id ON match_scores (seeker_id);
CREATE INDEX idx_match_scores_candidate_id ON match_scores (candidate_id);
