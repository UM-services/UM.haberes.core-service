package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ContableLegacyUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ContableLegacyGateway;

@Component
@RequiredArgsConstructor
public class ContableLegacyGatewayAdapter implements ContableLegacyGateway {
    private final ContableLegacyUseCase contableLegacyUseCase;

    @Override
    public void generarAsientoPorLegajo(Long legajoId, Integer anho, Integer mes) {
        contableLegacyUseCase.generateByLegajo(legajoId, anho, mes);
    }

    @Override
    public void eliminarImputacionesPorPeriodo(Integer anho, Integer mes) {
        contableLegacyUseCase.deleteAllByPeriodo(anho, mes);
    }
}
