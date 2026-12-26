package um.haberes.core.hexagonal.liquidaciones.individual.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.InelegibilidadIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.MotivoInelegibilidadIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ReglasIndividualGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AccionesLiquidacionIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.EstadoProcesoIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ResultadoProcesoIndividual;

/**
 * Reglas de negocio de liquidación individual.
 *
 * <p>Delega la elegibilidad en {@link ReglasIndividualGateway}, compartida con la
 * liquidación general, y traduce los motivos neutrales al vocabulario del slice individual.
 * No modifica el motor: lo valida antes y lo relee después.</p>
 */
@Component
public class LiquidacionIndividualReglas {

    public static final String MOTIVO_BLOQUEO =
            "La liquidación del período está bloqueada. Active «Forzar» para modificarla.";

    private final ReglasIndividualGateway reglas;

    private final NovedadGateway novedadCrossSlice;

    public LiquidacionIndividualReglas(ReglasIndividualGateway reglas, NovedadGateway novedadCrossSlice) {
        this.reglas = reglas;
        this.novedadCrossSlice = novedadCrossSlice;
    }

    public boolean estaBloqueada(Optional<LiquidacionView> liquidacion) {
        return reglas.estaBloqueada(bloqueado(liquidacion));
    }

    public AccionesLiquidacionIndividual acciones(Optional<LiquidacionView> liquidacion, boolean hayControl) {
        boolean bloqueado = estaBloqueada(liquidacion);
        return new AccionesLiquidacionIndividual(
                hayControl && !bloqueado,
                hayControl,
                liquidacion.isPresent(),
                true,
                bloqueado,
                bloqueado ? MOTIVO_BLOQUEO : null);
    }

    /** RN-01: la liquidación bloqueada sólo admite cambios con {@code forzar}. */
    public Optional<ResultadoProcesoIndividual> bloquearSiCorresponde(Optional<LiquidacionView> liquidacion,
                                                                      boolean forzar) {
        return reglas.bloqueo(bloqueado(liquidacion), forzar).map(this::toResultado);
    }

    /** RN-03: elegibilidad de la persona, con la misma decisión que el motor legado. */
    public Optional<ResultadoProcesoIndividual> validarPersona(Long legajoId, Integer anho, Integer mes) {
        return reglas.validarPersona(legajoId, anho, mes).map(this::toResultado);
    }

    /** RN-04: sólo se liquida si hay cargos activos, cargos con clase o novedades especiales. */
    public boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes,
                                     List<Integer> codigosNovedades) {
        return reglas.periodoLiquidable(legajoId, anho, mes, codigosNovedades);
    }

    /** RN-02: sin control del período no se puede liquidar ni generar cargos. */
    public boolean hayControl(Integer anho, Integer mes) {
        return reglas.hayControl(anho, mes);
    }

    public Optional<NovedadView> buscarNovedad(Long legajoId, Integer anho, Integer mes, Integer codigoId) {
        return novedadCrossSlice.porClaveSinDependencia(legajoId, anho, mes, codigoId);
    }

    private static Byte bloqueado(Optional<LiquidacionView> liquidacion) {
        return liquidacion.map(LiquidacionView::bloqueado).orElse(null);
    }

    private ResultadoProcesoIndividual toResultado(InelegibilidadIndividual inelegibilidad) {
        return ResultadoProcesoIndividual.de(estado(inelegibilidad.motivo()), inelegibilidad.mensaje());
    }

    private EstadoProcesoIndividual estado(MotivoInelegibilidadIndividual motivo) {
        return switch (motivo) {
            case BLOQUEADA -> EstadoProcesoIndividual.BLOQUEADA;
            case PERSONA_INEXISTENTE -> EstadoProcesoIndividual.PERSONA_INEXISTENTE;
            case SIN_LIQUIDACION_ANTERIOR -> EstadoProcesoIndividual.SIN_LIQUIDACION_ANTERIOR;
            case PERSONA_NO_LIQUIDABLE -> EstadoProcesoIndividual.PERSONA_NO_LIQUIDABLE;
        };
    }
}
