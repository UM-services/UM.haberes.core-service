package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.Set;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;

@Component
@RequiredArgsConstructor
public class GeneralNovedadGatewayAdapter implements NovedadGateway {

    private final GetNovedadViewsUseCase getNovedadViewsUseCase;

    @Override
    public Set<Long> legajosConNovedades(Integer anho, Integer mes) {
        return getNovedadViewsUseCase.legajosConNovedades(anho, mes);
    }
}
