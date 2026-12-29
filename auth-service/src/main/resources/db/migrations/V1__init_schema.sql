CREATE TABLE account_roles (
    id INTEGER PRIMARY KEY,
    role_name VARCHAR(32) UNIQUE NOT NULL
);
INSERT INTO account_roles(id, role_name) VALUES (1, 'ROLE_USER');
INSERT INTO account_roles(id, role_name) VALUES (2, 'ROLE_MODERATOR');
INSERT INTO account_roles(id, role_name) VALUES (3, 'ROLE_ADMIN');

CREATE TABLE account_statuses (
   id INTEGER PRIMARY KEY,
   status_name VARCHAR(32) UNIQUE NOT NULL
);
INSERT INTO account_statuses(id, status_name) VALUES (1, 'STATUS_ACTIVE');
INSERT INTO account_statuses(id, status_name) VALUES (2, 'STATUS_SUSPENDED');
INSERT INTO account_statuses(id, status_name) VALUES (3, 'STATUS_BANNED');


CREATE TABLE auth_accounts (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE,
    password_hash VARCHAR(255),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    status_id INTEGER NOT NULL REFERENCES account_statuses(id),
    role_id INTEGER NOT NULL REFERENCES account_roles(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE external_identities (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES auth_accounts(id) ON DELETE CASCADE,
    provider VARCHAR(32) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE(account_id, provider),
    UNIQUE(provider, provider_user_id)
);

CREATE TABLE outbox_events (
   id UUID PRIMARY KEY,
   aggregate_id UUID NOT NULL,
   event_type VARCHAR(64) NOT NULL,
   payload JSONB NOT NULL,
   created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
   published_at TIMESTAMPTZ
);

CREATE INDEX idx_outbox_unpublished ON outbox_events (created_at) WHERE published_at IS NULL;