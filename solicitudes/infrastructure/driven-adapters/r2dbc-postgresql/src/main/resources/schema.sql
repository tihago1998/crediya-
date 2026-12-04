-- Spring Boot lo ejecuta en cada arranque (spring.sql.init.mode=always).
-- Es idempotente: se puede correr muchas veces sin fallar ni duplicar datos.

CREATE TABLE IF NOT EXISTS estados (
    id     BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS tipo_prestamo (
    id     BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS solicitud (
    id                  BIGSERIAL PRIMARY KEY,
    documento_identidad VARCHAR(15) NOT NULL,
    monto               NUMERIC     NOT NULL,
    plazo               INTEGER     NOT NULL,
    id_tipo_prestamo    BIGINT      NOT NULL REFERENCES tipo_prestamo (id),
    id_estado           BIGINT      NOT NULL REFERENCES estados (id)
);

INSERT INTO estados (nombre)
VALUES ('Pendiente de revisión'), ('Aprobada'), ('Rechazada')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO tipo_prestamo (nombre)
VALUES ('Libre inversión'), ('Vivienda'), ('Vehículo'), ('Educación')
ON CONFLICT (nombre) DO NOTHING;
