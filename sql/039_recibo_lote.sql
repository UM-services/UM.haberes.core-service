-- Emisión masiva de recibos: job persistente e items por legajo.
-- No modifica tablas existentes. El ZIP lo genera el servicio de reportes.

CREATE TABLE IF NOT EXISTS recibo_lote_job (
  job_id VARCHAR(36) NOT NULL,
  anho SMALLINT NOT NULL,
  mes TINYINT NOT NULL,
  tipo VARCHAR(10) NOT NULL,
  estado VARCHAR(20) NOT NULL,
  total INT NOT NULL DEFAULT 0,
  procesados INT NOT NULL DEFAULT 0,
  emitidos INT NOT NULL DEFAULT 0,
  errores INT NOT NULL DEFAULT 0,
  errores_json LONGTEXT NULL,
  usuario_id BIGINT NULL,
  heartbeat DATETIME(6) NULL,
  iniciado DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  finalizado DATETIME(6) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (job_id),
  KEY idx_recibo_lote_job_periodo (anho, mes, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS recibo_lote_item (
  recibo_lote_item_id BIGINT NOT NULL AUTO_INCREMENT,
  job_id VARCHAR(36) NOT NULL,
  legajo_id INT(4) NOT NULL,
  recibo_id BIGINT NULL,
  estado VARCHAR(16) NOT NULL,
  error VARCHAR(500) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (recibo_lote_item_id),
  UNIQUE KEY uk_recibo_lote_item (job_id, legajo_id),
  KEY idx_recibo_lote_item_estado (job_id, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
