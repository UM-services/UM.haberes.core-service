-- Eliminación del campo `control_etec.codigo_adicional_directivo`.
--
-- El adicional directivo ETEC vuelve a usar el código fijo 990, administrado desde la pantalla
-- de Códigos. El período ya no guarda ni configura un código propio.
--
-- Idempotente: si la columna no existe (o el script ya se ejecutó), no hace nada.
--
-- IMPORTANTE: ejecutar DESPUÉS de desplegar la versión de haberes-core que ya no mapea el campo.
-- Si se ejecuta antes, el core actual falla con "Unknown column".

SET @existe := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'control_etec'
      AND COLUMN_NAME = 'codigo_adicional_directivo'
);

SET @sql := IF(@existe > 0,
    'ALTER TABLE control_etec DROP COLUMN codigo_adicional_directivo',
    'SELECT "control_etec.codigo_adicional_directivo: no existe, nada que hacer" AS resultado');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
