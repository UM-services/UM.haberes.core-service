package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

public interface ContableLegacyUseCase {
    void generateByLegajo(Long legajoId, Integer anho, Integer mes);
    void deleteAllByPeriodo(Integer anho, Integer mes);
}
