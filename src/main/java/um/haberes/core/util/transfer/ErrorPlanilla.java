package um.haberes.core.util.transfer;

/**
 * Error bloqueante detectado al leer una planilla de novedades.
 *
 * @param hoja     nombre de la hoja de Excel
 * @param fila     número de fila de Excel (1-based, tal como lo ve el usuario)
 * @param columna  nombre de la columna esperada
 * @param legajoId legajo si se pudo leer
 * @param codigoId código si se pudo leer
 * @param motivo   descripción del problema
 */
public record ErrorPlanilla(
        String hoja,
        int fila,
        String columna,
        Long legajoId,
        Integer codigoId,
        String motivo) {
}
