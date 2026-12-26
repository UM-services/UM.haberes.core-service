package um.haberes.core.hexagonal.liquidaciones.actividad.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.application.service.ActividadService;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class GetActividadByPeriodoUseCaseImpl implements GetActividadByPeriodoUseCase {
    private final ActividadService service;
    @Override public List<ActividadPeriodoView> porPeriodo(Integer anho, Integer mes) {
        return service.findAllByAnhoAndMes(anho, mes).stream()
                .map(a -> new ActividadPeriodoView(a.getLegajoId(), a.getDocente())).toList();
    }
}
