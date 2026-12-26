package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.GetAcreditacionByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.AcreditacionCargoClaseGateway;

@Component
@RequiredArgsConstructor
public class AcreditacionCargoClaseGatewayAdapter implements AcreditacionCargoClaseGateway {
    private final GetAcreditacionByPeriodoUseCase getAcreditacionByPeriodoUseCase;
    @Override public boolean acreditado(Integer anho, Integer mes) {
        return getAcreditacionByPeriodoUseCase.getAcreditacionByPeriodo(anho, mes)
                .map(a -> a.getAcreditado() != null && a.getAcreditado() == 1).orElse(false);
    }
}
