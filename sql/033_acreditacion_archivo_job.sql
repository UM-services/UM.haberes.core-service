-- Job de generación del archivo de acreditación masivo.
-- El archivo (LONGBLOB) va en una tabla aparte para que el polling y los updates de
-- estado no lo lean ni lo reescriban.
--
-- Idempotente: crea las tablas si no existen. La aplicación NO crea ni migra el esquema
-- (ddl-auto: none).

CREATE TABLE IF NOT EXISTS acreditacion_archivo_job (
  job_id VARCHAR(36) NOT NULL,
  banco VARCHAR(16) NOT NULL,
  estado VARCHAR(16) NOT NULL,
  etapa VARCHAR(32) NULL,
  anho INT(4) NOT NULL,
  mes INT(2) NOT NULL,
  fecha_pago DATETIME(6) NOT NULL,
  num_envio INT(4) NOT NULL DEFAULT 1,
  salida CHAR(1) NOT NULL DEFAULT 'T',
  dependencia_id INT(6) NOT NULL DEFAULT 0,
  codigo_id INT(6) NOT NULL DEFAULT 0,
  cci TINYINT(1) NOT NULL DEFAULT 0,
  completo TINYINT(1) NOT NULL DEFAULT 0,
  total_legajos INT(6) NOT NULL DEFAULT 0,
  procesados INT(6) NOT NULL DEFAULT 0,
  cantidad INT(6) NULL,
  total DECIMAL(18,2) NULL,
  nombre_archivo VARCHAR(120) NULL,
  hash_sha256 CHAR(64) NULL,
  rechazos_json LONGTEXT NULL,
  mensaje VARCHAR(500) NULL,
  intentos INT(4) NOT NULL DEFAULT 0,
  usuario_id BIGINT NULL,
  usuario_login VARCHAR(50) NULL,
  heartbeat DATETIME(6) NULL,
  iniciado DATETIME(6) NULL,
  finalizado DATETIME(6) NULL,
  created DATETIME(6) NOT NULL,
  updated DATETIME(6) NOT NULL,
  PRIMARY KEY (job_id),
  KEY idx_acred_archivo_job_periodo (anho, mes, banco, estado),
  KEY idx_acred_archivo_job_estado (estado, created),
  KEY idx_acred_archivo_job_orden (anho, mes, fecha_pago, banco, completo, estado, finalizado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS acreditacion_archivo_contenido (
  job_id VARCHAR(36) NOT NULL,
  nombre_archivo VARCHAR(120) NOT NULL,
  contenido LONGBLOB NOT NULL,
  hash_sha256 CHAR(64) NOT NULL,
  created DATETIME(6) NOT NULL,
  PRIMARY KEY (job_id),
  CONSTRAINT fk_acred_archivo_contenido_job
    FOREIGN KEY (job_id) REFERENCES acreditacion_archivo_job (job_id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
