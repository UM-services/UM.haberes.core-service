package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out;

import java.time.OffsetDateTime;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.EjercicioOrdenPago;

public interface EjercicioOrdenPagoGateway {
    EjercicioOrdenPago findByFecha(OffsetDateTime fecha);
}
