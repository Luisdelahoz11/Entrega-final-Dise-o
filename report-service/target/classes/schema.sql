-- ============================================================
-- REPORT SERVICE — Schema PostgreSQL (rediseñado)
-- Base de datos: report_db  |  Puerto Tomcat: 8091
--
-- Este MS NO almacena datos de otros servicios.
-- Solo persiste caché de reportes para no reconsultar
-- todos los MS en cada petición.
-- ============================================================

DROP TABLE IF EXISTS spare_parts CASCADE;
DROP TABLE IF EXISTS maintenance_usages CASCADE;
DROP TABLE IF EXISTS maintenances CASCADE;
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS rentals CASCADE;
DROP TABLE IF EXISTS employees CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS owners CASCADE;
DROP TABLE IF EXISTS bikes CASCADE;

-- ── Caché de reportes ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS report_cache (
    cache_id      SERIAL        PRIMARY KEY,
    report_type   VARCHAR(80)   NOT NULL,
    params_hash   VARCHAR(64)   NOT NULL,   -- SHA-256 de {tipo+from+to+extras}
    payload       TEXT          NOT NULL,   -- JSON completo del reporte
    generated_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    expires_at    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uq_report_cache UNIQUE (report_type, params_hash)
);
CREATE INDEX IF NOT EXISTS idx_cache_type    ON report_cache(report_type);
CREATE INDEX IF NOT EXISTS idx_cache_expires ON report_cache(expires_at);
