-- Расширение основной сущности: клиенты

ALTER TABLE clients
    ADD COLUMN client_uuid UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN client_code VARCHAR(20) NOT NULL
        DEFAULT ('CL-' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 8))),
    ADD COLUMN client_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN total_visits INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN marketing_consent BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN is_archived BOOLEAN NOT NULL DEFAULT FALSE;

-- Ограничения целостности клиентов

ALTER TABLE clients
    ADD CONSTRAINT uq_clients_uuid UNIQUE (client_uuid),
    ADD CONSTRAINT uq_clients_code UNIQUE (client_code),
    ADD CONSTRAINT chk_clients_status
        CHECK (client_status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    ADD CONSTRAINT chk_clients_visits
        CHECK (total_visits >= 0),
    ADD CONSTRAINT chk_clients_version
        CHECK (version >= 0);

-- Вычисляемый показатель активности клиента

ALTER TABLE clients
    ADD COLUMN engagement_level VARCHAR(10)
    GENERATED ALWAYS AS (
        CASE
            WHEN total_visits >= 50 THEN 'HIGH'
            WHEN total_visits >= 10 THEN 'MEDIUM'
            ELSE 'LOW'
        END
    ) STORED;

-- Индексы для поиска и фильтрации клиентов

CREATE INDEX idx_clients_status
    ON clients(client_status);

CREATE INDEX idx_clients_archived
    ON clients(is_archived);

CREATE INDEX idx_clients_engagement
    ON clients(engagement_level);

CREATE INDEX idx_clients_code
    ON clients(client_code);

-- Справочник типов абонементов

CREATE TABLE membership_types (
    code VARCHAR(30) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    duration_months INTEGER,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_membership_duration
        CHECK (duration_months IS NULL OR duration_months > 0)
);

-- Перенос существующих типов в справочник

INSERT INTO membership_types (code, name, description, duration_months)
VALUES
    ('MONTHLY', 'Месячный', 'Абонемент на один месяц', 1),
    ('QUARTERLY', 'Квартальный', 'Абонемент на три месяца', 3),
    ('SINGLE_VISIT', 'Разовое посещение', 'Одно посещение фитнес-клуба', NULL),
    ('YEARLY', 'Годовой', 'Абонемент на двенадцать месяцев', 12);

-- Связь существующих заявок со справочником

ALTER TABLE membership_applications
    ADD CONSTRAINT fk_membership_applications_types
    FOREIGN KEY (membership_type)
    REFERENCES membership_types(code);
