package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.InelegibilidadIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.MotivoInelegibilidadIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ReglasIndividualGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.in.ReglasElegibilidadUseCase;

@Component
@RequiredArgsConstructor
public class ReglasIndividualGatewayAdapter implements ReglasIndividualGateway {

    private final ReglasElegibilidadUseCase reglasElegibilidadUseCase;

    @Override
    public boolean estaBloqueada(Byte bloqueado) {
        return reglasElegibilidadUseCase.estaBloqueada(bloqueado);
    }

    @Override
    public Optional<InelegibilidadIndividual> bloqueo(Byte bloqueado, boolean forzar) {
        return reglasElegibilidadUseCase.bloqueo(bloqueado, forzar)
                .map(inelegibilidad -> new InelegibilidadIndividual(
                        MotivoInelegibilidadIndividual.valueOf(inelegibilidad.motivo().name()),
                        inelegibilidad.mensaje()));
    }

    @Override
    public Optional<InelegibilidadIndividual> validarPersona(Long legajoId, Integer anho, Integer mes) {
        return reglasElegibilidadUseCase.validarPersona(legajoId, anho, mes)
                .map(inelegibilidad -> new InelegibilidadIndividual(
                        MotivoInelegibilidadIndividual.valueOf(inelegibilidad.motivo().name()),
                        inelegibilidad.mensaje()));
    }

    @Override
    public boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes, List<Integer> codigosNovedades) {
        return reglasElegibilidadUseCase.periodoLiquidable(legajoId, anho, mes, codigosNovedades);
    }

    @Override
    public boolean hayControl(Integer anho, Integer mes) {
        return reglasElegibilidadUseCase.hayControl(anho, mes);
    }
}
