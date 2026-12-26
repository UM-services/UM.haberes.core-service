package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.InelegibilidadGeneral;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionSnapshotGeneral;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.MotivoInelegibilidadGeneral;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.ReglasLiquidacionGeneralGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.in.ReglasElegibilidadUseCase;

@Component
@RequiredArgsConstructor
public class ReglasLiquidacionGeneralGatewayAdapter implements ReglasLiquidacionGeneralGateway {

    private final ReglasElegibilidadUseCase reglasElegibilidadUseCase;

    @Override
    public boolean estaBloqueada(Optional<LiquidacionSnapshotGeneral> liquidacion) {
        return reglasElegibilidadUseCase.estaBloqueada(bloqueado(liquidacion));
    }

    @Override
    public Optional<InelegibilidadGeneral> bloqueo(Optional<LiquidacionSnapshotGeneral> liquidacion,
            boolean forzar) {
        return reglasElegibilidadUseCase.bloqueo(bloqueado(liquidacion), forzar)
                .map(inelegibilidad -> new InelegibilidadGeneral(
                        MotivoInelegibilidadGeneral.valueOf(inelegibilidad.motivo().name()),
                        inelegibilidad.mensaje()));
    }

    @Override
    public Optional<InelegibilidadGeneral> validarPersona(Long legajoId, Integer anho, Integer mes) {
        return reglasElegibilidadUseCase.validarPersona(legajoId, anho, mes)
                .map(inelegibilidad -> new InelegibilidadGeneral(
                        MotivoInelegibilidadGeneral.valueOf(inelegibilidad.motivo().name()),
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

    @Override
    public List<Integer> codigosNovedades(Long legajoId, Integer anho, Integer mes) {
        return reglasElegibilidadUseCase.codigosNovedades(legajoId, anho, mes);
    }

    private static Byte bloqueado(Optional<LiquidacionSnapshotGeneral> liquidacion) {
        return liquidacion.map(LiquidacionSnapshotGeneral::bloqueado).orElse(null);
    }
}
