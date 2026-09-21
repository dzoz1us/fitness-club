-- Выполнить в psql от имени postgres:
-- CREATE DATABASE fitness_club;
-- \c fitness_club
-- \i schema.sql

DROP TABLE IF EXISTS membership_applications;
DROP TABLE IF EXISTS clients;

CREATE TABLE clients (
    id           BIGSERIAL PRIMARY KEY,
    full_name    VARCHAR(150) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    phone        VARCHAR(30)  NOT NULL,
    birth_date   DATE         NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_client_email CHECK (email LIKE '%@%.%')
);

CREATE TABLE membership_applications (
    id               BIGSERIAL PRIMARY KEY,
    client_id        BIGINT        NOT NULL,
    membership_type  VARCHAR(30)   NOT NULL,
    status           VARCHAR(30)   NOT NULL,
    price            NUMERIC(10,2) NOT NULL,
    start_date       DATE          NOT NULL,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    comment          VARCHAR(500),
    CONSTRAINT fk_application_client FOREIGN KEY (client_id)
        REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT chk_price_positive CHECK (price > 0),
    CONSTRAINT chk_type   CHECK (membership_type IN
        ('MONTHLY','QUARTERLY','YEARLY','SINGLE_VISIT')),
    CONSTRAINT chk_status CHECK (status IN
        ('NEW','APPROVED','REJECTED','CANCELLED','COMPLETED'))
);

CREATE INDEX idx_application_status ON membership_applications(status);
CREATE INDEX idx_application_client ON membership_applications(client_id);

-- Тестовые данные
INSERT INTO clients (full_name, email, phone, birth_date) VALUES
('Иванов Иван Иванович',      'ivanov@mail.ru',     '+79001112233', '1990-05-12'),
('Петрова Анна Сергеевна',    'petrova@mail.ru',    '+79002223344', '1995-08-23'),
('Сидоров Пётр Алексеевич',   'sidorov@mail.ru',    '+79003334455', '1988-02-15'),
('Кузнецова Мария Ивановна',  'kuznetsova@mail.ru', '+79004445566', '2000-11-30'),
('Смирнов Олег Викторович',   'smirnov@mail.ru',    '+79005556677', '1993-07-04');

INSERT INTO membership_applications
(client_id, membership_type, status, price, start_date, comment) VALUES
(1,'MONTHLY',     'NEW',       2500.00, '2026-02-01','Хочу начать тренировки'),
(2,'YEARLY',      'APPROVED',  24000.00,'2026-01-15','Годовой со скидкой'),
(3,'QUARTERLY',   'APPROVED',  7000.00, '2026-02-10', NULL),
(4,'SINGLE_VISIT','NEW',       500.00,  '2026-02-20','Разовое посещение'),
(5,'MONTHLY',     'COMPLETED', 2500.00, '2025-11-01','Абонемент использован'),
(1,'QUARTERLY',   'CANCELLED', 7000.00, '2026-01-05','Передумал'),
(2,'MONTHLY',     'REJECTED',  2500.00, '2025-12-20','Нет справки'),
(3,'YEARLY',      'NEW',       24000.00,'2026-03-01','Хочу премиум'),
(4,'MONTHLY',     'APPROVED',  2500.00, '2026-02-25', NULL),
(5,'QUARTERLY',   'NEW',       7000.00, '2026-03-15','После отпуска');