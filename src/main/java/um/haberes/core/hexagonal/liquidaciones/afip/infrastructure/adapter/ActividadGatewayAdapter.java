package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ActividadPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.ActividadGateway;

@Component
@RequiredArgsConstructor
public class ActividadGatewayAdapter implements ActividadGateway {

    private final GetActividadByPeriodoUseCase getActividadByPeriodoUseCase;

    @Override
    public List<ActividadPeriodoView> porPeriodo(Integer anho, Integer mes) {
        return getActividadByPeriodoUseCase.porPeriodo(anho, mes).stream()
                .map(actividad -> new ActividadPeriodoView(actividad.legajoId(), actividad.docente()))
                .toList();
    }
}
