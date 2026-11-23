
CREATE TABLE client_tags (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_client_tags_client
        FOREIGN KEY (client_id)
        REFERENCES clients(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_client_tags_client_name
        UNIQUE (client_id, name)
);

CREATE INDEX idx_client_tags_client_id
    ON client_tags(client_id);


CREATE TABLE client_notes (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_client_notes_client
        FOREIGN KEY (client_id)
        REFERENCES clients(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_client_notes_client_id
    ON client_notes(client_id);

CREATE INDEX idx_client_notes_created_at
    ON client_notes(created_at);
