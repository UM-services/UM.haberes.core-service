package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;

/** Estado del período para la pantalla de imputación masiva. */
public interface GetAsientoSueldosPeriodoUseCase {

    AsientoSueldosPeriodo getPeriodo(Integer anho, Integer mes);
}
