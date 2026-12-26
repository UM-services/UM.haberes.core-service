package um.haberes.core.hexagonal.etec.presentismo_horas.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecPeriodoAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.GetAcreditacionByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class EtecPeriodoAcreditacionHorasGatewayAdapter implements EtecPeriodoAcreditacionGateway {

    private final GetAcreditacionByPeriodoUseCase getAcreditacionByPeriodoUseCase;

    @Override
    public boolean estaAcreditado(Integer anho, Integer mes) {
        return getAcreditacionByPeriodoUseCase.getAcreditacionByPeriodo(anho, mes)
                .map(acreditacion -> acreditacion.getAcreditado() != null
                        && acreditacion.getAcreditado() == 1)
                .orElse(false);
    }
}
