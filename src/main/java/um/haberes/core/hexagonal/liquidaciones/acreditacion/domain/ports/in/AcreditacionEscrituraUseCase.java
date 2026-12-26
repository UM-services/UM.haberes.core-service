package um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.model.Acreditacion;

/**
 * Operaciones de lectura y escritura por datos planos que necesitan otros slices sin
 * acoplarse al modelo de dominio de acreditación.
 */
public interface AcreditacionEscrituraUseCase {

    Optional<Acreditacion> findByPeriodo(Integer anho, Integer mes);

    Acreditacion crear(Datos datos);

    Optional<Acreditacion> actualizar(Long acreditacionId, Datos datos);

    record Datos(Integer anho, Integer mes, Byte acreditado, OffsetDateTime limiteNovedades,
                 OffsetDateTime fechaContable, Integer ordenContable, BigDecimal sueldosOriginal,
                 BigDecimal sueldosAjustados, BigDecimal contribucionesPatronales) {
    }
}
