CREATE TABLE IF NOT EXISTS ai_requests (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL REFERENCES users(id),
    prompt       TEXT NOT NULL,
    response     TEXT,
    model_used   VARCHAR(100),
    tokens_used  INTEGER,
    cached       BOOLEAN NOT NULL DEFAULT FALSE,
    requested_at TIMESTAMP NOT NULL DEFAULT NOW(),
    duration_ms  BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ai_requests_user ON ai_requests(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_requests_requested_at ON ai_requests(requested_at DESC);
