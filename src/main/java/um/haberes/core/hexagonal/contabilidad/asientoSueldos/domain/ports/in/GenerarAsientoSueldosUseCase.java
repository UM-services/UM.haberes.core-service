package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DatosAsientoSueldos;

/**
 * Persiste el asiento de sueldos en tesoreria-core y actualiza la acreditación del período.
 * Si la actualización de la acreditación falla, compensa borrando el asiento recién creado.
 */
public interface GenerarAsientoSueldosUseCase {

    AsientoSueldosResultado generar(DatosAsientoSueldos datos);
}
