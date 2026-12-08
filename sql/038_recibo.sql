-- Recibo de haberes: cabecera con snapshot inmutable y eventos de emisión/entrega.
--
-- `contenido_json` guarda el recibo completo (4 secciones, líneas y totales) para que
-- el PDF se renderice desde el snapshot y no desde datos vivos. No modifica tablas
-- existentes.

CREATE TABLE IF NOT EXISTS recibo (
  recibo_id BIGINT NOT NULL AUTO_INCREMENT,
  numero VARCHAR(30) NOT NULL,
  secuencia INT NOT NULL,
  legajo_id INT(4) NOT NULL,
  anho SMALLINT NOT NULL,
  mes TINYINT NOT NULL,
  tipo VARCHAR(10) NOT NULL,
  estado VARCHAR(15) NOT NULL,
  fecha_emision DATETIME(6) NOT NULL,
  hash_contenido CHAR(64) NOT NULL,
  codigo_verificacion VARCHAR(32) NOT NULL,
  contenido_json LONGTEXT NOT NULL,
  total_remunerativo DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  total_no_remunerativo DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  total_deduccion DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  total_neto DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  total_contribuciones DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (recibo_id),
  UNIQUE KEY uk_recibo_numero (numero),
  UNIQUE KEY uk_recibo_codigo (codigo_verificacion),
  UNIQUE KEY uk_recibo_periodo_tipo_secuencia (anho, mes, tipo, secuencia),
  KEY idx_recibo_legajo_periodo (legajo_id, anho, mes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS recibo_evento (
  recibo_evento_id BIGINT NOT NULL AUTO_INCREMENT,
  recibo_id BIGINT NOT NULL,
  evento VARCHAR(20) NOT NULL,
  usuario_id BIGINT NULL,
  fecha DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  ip VARCHAR(45) NULL,
  detalle VARCHAR(500) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (recibo_evento_id),
  KEY idx_recibo_evento_recibo (recibo_id, fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
