package um.haberes.core.hexagonal.liquidaciones.sijp.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlUseCase;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.PersonaFiscalSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.LegajoControlSijpGateway;

@Component
@RequiredArgsConstructor
public class LegajoControlSijpGatewayAdapter implements LegajoControlSijpGateway {

    private final LegajoControlUseCase legajoControlUseCase;

    @Override
    public List<LegajoControlSijpView> liquidadosSijp(Integer anho, Integer mes) {
        return legajoControlUseCase.liquidadosSijp(anho, mes).stream()
                .map(legajo -> {
                    var p = legajo.persona();
                    PersonaFiscalSijpView persona = p == null ? null : new PersonaFiscalSijpView(
                            p.legajoId(), p.cuil(), p.apellido(), p.nombre(), p.estado(), p.estadoAfip(),
                            p.situacionAfip(), p.actividadAfip(), p.localidadAfip(),
                            p.modeloContratacionAfip(), p.obraSocial());
                    return new LegajoControlSijpView(legajo.legajoId(), persona);
                })
                .toList();
    }
}
