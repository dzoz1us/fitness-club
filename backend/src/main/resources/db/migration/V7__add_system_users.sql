CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,

    username VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    role VARCHAR(20) NOT NULL DEFAULT 'TRAINER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_app_users_username UNIQUE (username),
    CONSTRAINT uq_app_users_email UNIQUE (email),

    CONSTRAINT chk_app_users_role
        CHECK (role IN ('ADMIN', 'MANAGER', 'TRAINER'))
);

CREATE INDEX idx_app_users_role
    ON app_users(role);

CREATE INDEX idx_app_users_enabled
    ON app_users(enabled);