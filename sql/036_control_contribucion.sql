-- Catálogo de contribuciones patronales por período para el recibo.
--
-- Tabla nueva y aditiva: no modifica `control` ni sus tasas. El seed inicial copia
-- jubilación, INSSJP, obra social, ANSAL y FSR desde `control`; ART, SCVO y las
-- contribuciones convencionales se cargan/ajustan desde la pantalla.
--
-- base_afip: 1 = previsional, 5 = INSSJP, 8 = contribuciones OS/FSR, 9 = LRT.
--            NULL/0 = importe fijo (por ejemplo SCVO o una contribución convencional).

CREATE TABLE IF NOT EXISTS control_contribucion (
  control_contribucion_id BIGINT NOT NULL AUTO_INCREMENT,
  anho SMALLINT NOT NULL,
  mes TINYINT NOT NULL,
  codigo VARCHAR(10) NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  base_afip TINYINT NULL,
  tasa DECIMAL(9,4) NOT NULL DEFAULT 0.0000,
  importe_fijo DECIMAL(16,2) NOT NULL DEFAULT 0.00,
  tipo VARCHAR(20) NOT NULL,
  rubro VARCHAR(20) NOT NULL,
  orden INT NOT NULL DEFAULT 0,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  observacion VARCHAR(200) NULL,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (control_contribucion_id),
  UNIQUE KEY uk_control_contribucion_periodo_codigo (anho, mes, codigo),
  KEY idx_control_contribucion_periodo (anho, mes, orden)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
