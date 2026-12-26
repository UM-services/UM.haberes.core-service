package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.in;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.Inelegibilidad;

/** Reglas de elegibilidad compartidas por los procesos de liquidación. */
public interface ReglasElegibilidadUseCase {

    boolean estaBloqueada(Byte bloqueado);

    Optional<Inelegibilidad> bloqueo(Byte bloqueado, boolean forzar);

    Optional<Inelegibilidad> validarPersona(Long legajoId, Integer anho, Integer mes);

    boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes, List<Integer> codigosNovedades);

    boolean hayControl(Integer anho, Integer mes);

    List<Integer> codigosNovedades(Long legajoId, Integer anho, Integer mes);
}
