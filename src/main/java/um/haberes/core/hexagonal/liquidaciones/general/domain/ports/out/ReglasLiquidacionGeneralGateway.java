package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.general.domain.model.InelegibilidadGeneral;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionSnapshotGeneral;

public interface ReglasLiquidacionGeneralGateway {

    boolean estaBloqueada(Optional<LiquidacionSnapshotGeneral> liquidacion);

    Optional<InelegibilidadGeneral> bloqueo(Optional<LiquidacionSnapshotGeneral> liquidacion, boolean forzar);

    Optional<InelegibilidadGeneral> validarPersona(Long legajoId, Integer anho, Integer mes);

    boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes, List<Integer> codigosNovedades);

    boolean hayControl(Integer anho, Integer mes);

    List<Integer> codigosNovedades(Long legajoId, Integer anho, Integer mes);
}
