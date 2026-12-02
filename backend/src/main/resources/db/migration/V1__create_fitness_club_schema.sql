CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    birth_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_client_email CHECK (email LIKE '%@%.%')
);

CREATE TABLE membership_applications (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    membership_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    start_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    comment VARCHAR(500),
    CONSTRAINT fk_application_client FOREIGN KEY (client_id)
        REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT chk_price_positive CHECK (price > 0),
    CONSTRAINT chk_type CHECK (membership_type IN
        ('MONTHLY', 'QUARTERLY', 'YEARLY', 'SINGLE_VISIT')),
    CONSTRAINT chk_status CHECK (status IN
        ('NEW', 'APPROVED', 'REJECTED', 'CANCELLED', 'COMPLETED'))
);

CREATE INDEX idx_application_status ON membership_applications(status);
CREATE INDEX idx_application_client ON membership_applications(client_id);
