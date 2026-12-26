package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.NovedadesReglasGateway;

@Component
@RequiredArgsConstructor
public class NovedadesReglasGatewayAdapter implements NovedadesReglasGateway {

    private final GetNovedadViewsUseCase getNovedadViewsUseCase;

    @Override
    public List<Integer> codigosPorLegajo(Long legajoId, Integer anho, Integer mes) {
        return getNovedadViewsUseCase.porLegajo(legajoId, anho, mes).stream()
                .map(novedad -> novedad.codigoId())
                .toList();
    }
}
