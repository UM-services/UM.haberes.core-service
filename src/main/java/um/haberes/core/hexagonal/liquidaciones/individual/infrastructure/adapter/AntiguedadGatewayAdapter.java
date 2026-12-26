package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AntiguedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.AntiguedadGateway;

@Component
@RequiredArgsConstructor
public class AntiguedadGatewayAdapter implements AntiguedadGateway {

    private final GetAntiguedadByLegajoUseCase getAntiguedadByLegajoUseCase;

    @Override
    public AntiguedadView porLegajo(Long legajoId, Integer anho, Integer mes) {
        var view = getAntiguedadByLegajoUseCase.porLegajo(legajoId, anho, mes);
        return new AntiguedadView(view.mesesDocentes(), view.mesesAdministrativos(), view.mesesEtec(),
                view.indiceDocente(), view.indiceAdministrativo());
    }
}
