package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Resumen del último archivo completo de un banco para un período/fecha. */
public record ResumenArchivoAcreditacion(BancoArchivoAcreditacion banco, String jobId,
        EstadoArchivoAcreditacionJob estado, Integer cantidad, BigDecimal total, boolean completo,
        LocalDateTime generadoEn) {

    public static ResumenArchivoAcreditacion sinArchivo(BancoArchivoAcreditacion banco) {
        return new ResumenArchivoAcreditacion(banco, null, null, null, null, false, null);
    }
}
