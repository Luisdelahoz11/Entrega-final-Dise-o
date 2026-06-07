-- ============================================================
-- RESERVATION SERVICE - Base de datos PostgreSQL
-- BikeShare System
-- ============================================================

-- Crear base de datos (ejecutar como superusuario)
-- CREATE DATABASE reservation_db;
-- \c reservation_db

-- ============================================================
-- TABLA: reservations
-- ============================================================
CREATE TABLE IF NOT EXISTS reservations (
    id               SERIAL PRIMARY KEY,
    client_id        INT NOT NULL,
    bike_id          INT NOT NULL,
    date_from        TIMESTAMP NOT NULL,
    date_to          TIMESTAMP NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
                     -- PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA
    total_price      DECIMAL(12,2),
    cancel_reason    VARCHAR(500),
    cancelled_by     VARCHAR(20),    -- 'CLIENTE' o 'ADMIN'
    created_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- TABLA: reservation_accessories
-- ============================================================
CREATE TABLE IF NOT EXISTS reservation_accessories (
    id              SERIAL PRIMARY KEY,
    reservation_id  INT NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
    accessory_name  VARCHAR(100) NOT NULL,
    quantity        INT NOT NULL DEFAULT 1,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- ÍNDICES para mejorar rendimiento
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_reservations_client    ON reservations(client_id);
CREATE INDEX IF NOT EXISTS idx_reservations_bike      ON reservations(bike_id);
CREATE INDEX IF NOT EXISTS idx_reservations_status    ON reservations(status);
CREATE INDEX IF NOT EXISTS idx_reservations_dates     ON reservations(date_from, date_to);
CREATE INDEX IF NOT EXISTS idx_acc_reservation        ON reservation_accessories(reservation_id);

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================
INSERT INTO reservations (client_id, bike_id, date_from, date_to, status, total_price)
VALUES
    (1, 101, NOW() + INTERVAL '1 day', NOW() + INTERVAL '2 days', 'CONFIRMADA', 45000),
    (2, 102, NOW() + INTERVAL '3 days', NOW() + INTERVAL '4 days', 'PENDIENTE',  90000),
    (1, 103, NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', 'COMPLETADA', 45000),
    (3, 104, NOW() + INTERVAL '7 days', NOW() + INTERVAL '8 days', 'CONFIRMADA', 45000);

INSERT INTO reservation_accessories (reservation_id, accessory_name, quantity)
VALUES
    (1, 'casco',   1),
    (1, 'candado', 1),
    (2, 'luces',   1);
