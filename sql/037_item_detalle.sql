-- Traza de cálculo por concepto para el recibo.
--
-- Tabla nueva y aditiva: no modifica `item`. La completa el builder del recibo
-- con cantidad, unidad, base y porcentaje derivados de cargos, novedades y control.
-- La clave funcional es (legajo_id, anho, mes, codigo_id).

CREATE TABLE IF NOT EXISTS item_detalle (
  item_detalle_id BIGINT NOT NULL AUTO_INCREMENT,
  legajo_id INT(4) NOT NULL,
  anho SMALLINT NOT NULL,
  mes TINYINT NOT NULL,
  codigo_id SMALLINT NOT NULL,
  cantidad DECIMAL(16,4) NOT NULL DEFAULT 1.0000,
  unidad VARCHAR(10) NOT NULL DEFAULT 'U',
  base_calculo DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  porcentaje DECIMAL(9,4) NULL,
  origen VARCHAR(30) NOT NULL DEFAULT 'ITEM',
  orden INT NOT NULL DEFAULT 0,
  observacion VARCHAR(200) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (item_detalle_id),
  UNIQUE KEY uk_item_detalle (legajo_id, anho, mes, codigo_id),
  KEY idx_item_detalle_periodo (anho, mes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
