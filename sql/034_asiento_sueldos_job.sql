-- Job de generación de imputaciones individuales del período (imputación masiva de haberes).
--
-- El job ejecuta el mismo circuito que frmAsiento.cmdGenerarIndividuales: limpia las
-- imputaciones del período, borra las diferencias y vuelve a generar cada legajo acreditado.
--
-- Idempotente: crea la tabla si no existe. La aplicación NO crea ni migra el esquema
-- (ddl-auto: none).

CREATE TABLE IF NOT EXISTS contable_asiento_sueldos_job (
  job_id VARCHAR(36) NOT NULL,
  estado VARCHAR(16) NOT NULL,
  etapa VARCHAR(32) NULL,
  anho INT(4) NOT NULL,
  mes INT(2) NOT NULL,
  total_legajos INT(6) NOT NULL DEFAULT 0,
  procesados INT(6) NOT NULL DEFAULT 0,
  errores_json LONGTEXT NULL,
  mensaje VARCHAR(500) NULL,
  intentos INT(4) NOT NULL DEFAULT 0,
  usuario_id BIGINT NULL,
  usuario_login VARCHAR(50) NULL,
  heartbeat DATETIME(6) NULL,
  iniciado DATETIME(6) NULL,
  finalizado DATETIME(6) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (job_id),
  KEY idx_asiento_sueldos_job_periodo (anho, mes, estado),
  KEY idx_asiento_sueldos_job_estado (estado, created)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
