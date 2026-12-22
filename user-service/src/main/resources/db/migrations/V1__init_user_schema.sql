CREATE TABLE users (
   id         UUID PRIMARY KEY,
   steam_id   VARCHAR(20) UNIQUE,
   username   VARCHAR(100) NOT NULL,
   avatar_url VARCHAR(255),
   status     VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
   created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
   last_login_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_username ON users (username);