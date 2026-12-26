package um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in;

public interface GenerarPlanillaContratadosUseCase {
    String generatePlanillaContratados(Integer anho, Integer mes);
}
