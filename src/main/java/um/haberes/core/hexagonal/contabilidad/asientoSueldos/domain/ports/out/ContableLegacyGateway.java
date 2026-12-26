package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

/** Acciones contables legacy necesarias para el asiento de sueldos. */
public interface ContableLegacyGateway {

    void generarAsientoPorLegajo(Long legajoId, Integer anho, Integer mes);

    void eliminarImputacionesPorPeriodo(Integer anho, Integer mes);
}
