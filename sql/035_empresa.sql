-- Datos del empleador para el recibo y el LSD v2.
--
-- Tabla nueva y aditiva: no reemplaza ni modifica ninguna tabla existente.
-- El CUIT deja de estar hardcodeado en el código y pasa a ser configuración.

CREATE TABLE IF NOT EXISTS empresa (
  empresa_id BIGINT NOT NULL AUTO_INCREMENT,
  razon_social VARCHAR(200) NOT NULL,
  cuit VARCHAR(11) NOT NULL,
  domicilio VARCHAR(200) NOT NULL,
  localidad VARCHAR(100) NULL,
  logo_path VARCHAR(255) NULL,
  certificado_path VARCHAR(255) NULL,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  created DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (empresa_id),
  UNIQUE KEY uk_empresa_cuit (cuit),
  KEY idx_empresa_activo (activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
