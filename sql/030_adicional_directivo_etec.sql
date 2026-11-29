-- Adicional Directivo ETEC.
--
-- El concepto usa el código fijo 990 'ADICIONAL DIRECTIVO ETEC', administrado desde la
-- pantalla de Códigos. El período no guarda ni configura un código propio
-- (`control_etec.codigo_adicional_directivo` fue eliminado; ver
-- `sql/032_drop_control_etec_codigo_adicional_directivo.sql`).
--
-- Este script se conserva como marcador histórico: no inserta ningún código.

SELECT 'Adicional Directivo ETEC: código fijo 990 administrado en Códigos' AS resultado;
