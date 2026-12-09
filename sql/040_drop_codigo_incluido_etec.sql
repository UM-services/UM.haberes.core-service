-- Eliminación del flag `codigo.incluido_etec`.
--
-- El flag alimentaba el endpoint `/item/onlyETEC` y la clasificación `onlyETEC` del SIJP.
-- Esas lógicas se retiran: el tratamiento ETEC del SIJP y el tipo de empresa 7 del LSD pasan a
-- depender del código 70 (jubilación secundario) y de las horas ETEC del legajo.
--
-- Idempotente: si la columna no existe (o el script ya se ejecutó), no hace nada.
--
-- IMPORTANTE: ejecutar con `haberes-core` detenido o DESPUÉS de desplegar la versión que ya no
-- mapea el campo. Si se ejecuta con el core viejo levantado, éste falla con "Unknown column".
--
-- Backfill de referencia (códigos que tenían incluido_etec = 1 al 2026-12-08; no se migran a
-- ningún lado, quedan sólo como registro histórico):
--   3, 29, 39, 979, 984, 985, 986, 987, 988, 989, 990.

SET @existe := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'codigo'
      AND COLUMN_NAME = 'incluido_etec'
);

SET @sql := IF(@existe > 0,
    'ALTER TABLE codigo DROP COLUMN incluido_etec',
    'SELECT "codigo.incluido_etec: no existe, nada que hacer" AS resultado');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
