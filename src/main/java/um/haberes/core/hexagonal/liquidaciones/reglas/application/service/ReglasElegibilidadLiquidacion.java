package um.haberes.core.hexagonal.liquidaciones.reglas.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.CodigoNovedadReglas;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.Inelegibilidad;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.MotivoInelegibilidad;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.in.ReglasElegibilidadUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosActivosReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosClaseReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.ControlPeriodoReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.LiquidacionAnteriorReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.NovedadesReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.PersonaElegibilidadReglasGateway;

/**
 * Reglas de elegibilidad compartidas por la liquidación individual y la general.
 *
 * <p>Devuelve motivos neutrales ({@link MotivoInelegibilidad}) para que cada slice los traduzca a
 * su propio vocabulario sin acoplarse al otro. No modifica el motor de liquidación: lo valida
 * antes y lo relee después.</p>
 */
@Component
@RequiredArgsConstructor
public class ReglasElegibilidadLiquidacion implements ReglasElegibilidadUseCase {

    public static final String MOTIVO_BLOQUEO =
            "La liquidación del período está bloqueada. Active «Forzar» para modificarla.";

    private static final byte BLOQUEADO = 1;
    private static final int ESTADO_BAJA = 9;
    private static final int ESTADO_ACTIVO = 1;
    private static final String LIQUIDA_SI = "S";
    private static final String LIQUIDA_NO = "N";

    private final LiquidacionAnteriorReglasGateway liquidacionAnteriorGateway;

    private final ControlPeriodoReglasGateway controlPeriodoGateway;

    private final PersonaElegibilidadReglasGateway personaGateway;

    private final CargosActivosReglasGateway cargosActivosGateway;

    private final CargosClaseReglasGateway cargosClaseGateway;

    private final NovedadesReglasGateway novedadesGateway;

    @Override
    public boolean estaBloqueada(Byte bloqueado) {
        return bloqueado != null && bloqueado == BLOQUEADO;
    }

    /** RN-01: la liquidación bloqueada sólo admite cambios con {@code forzar}. */
    @Override
    public Optional<Inelegibilidad> bloqueo(Byte bloqueado, boolean forzar) {
        if (!forzar && estaBloqueada(bloqueado)) {
            return Optional.of(Inelegibilidad.de(MotivoInelegibilidad.BLOQUEADA, MOTIVO_BLOQUEO));
        }
        return Optional.empty();
    }

    /**
     * RN-03: elegibilidad de la persona, con la misma decisión que el motor legado.
     *
     * <p>La corrección de {@code liquida} a {@code "N"} también se replica: es un dato que el
     * proceso dejaba corregido al detectar el caso.</p>
     */
    @Override
    public Optional<Inelegibilidad> validarPersona(Long legajoId, Integer anho, Integer mes) {
        var persona = personaGateway.porLegajo(legajoId);
        if (persona.isEmpty()) {
            return Optional.of(Inelegibilidad.de(MotivoInelegibilidad.PERSONA_INEXISTENTE,
                    "El legajo no existe."));
        }
        var personaView = persona.get();
        Integer estado = personaView.estado();
        String liquida = personaView.liquida();
        if (esBajaNoLiquida(estado, liquida)) {
            var anterior = liquidacionAnteriorGateway.porPeriodoAnterior(legajoId, anho, mes);
            if (anterior.map(l -> esLiquidadaActiva(l.estado(), l.liquida())).orElse(false)) {
                return Optional.of(Inelegibilidad.de(MotivoInelegibilidad.SIN_LIQUIDACION_ANTERIOR,
                        "El legajo no registra liquidación anterior válida."));
            }
        }
        if (!esActivoLiquida(estado, liquida)) {
            var anterior = liquidacionAnteriorGateway.porPeriodoAnterior(legajoId, anho, mes);
            if (anterior.map(l -> esBajaLiquidada(l.estado(), l.liquida())).orElse(false)) {
                personaGateway.marcarNoLiquida(legajoId);
                return Optional.of(Inelegibilidad.de(MotivoInelegibilidad.PERSONA_NO_LIQUIDABLE,
                        "El legajo no está en estado liquidable."));
            }
        }
        return Optional.empty();
    }

    /** RN-04: sólo se liquida si hay cargos activos, cargos con clase o novedades especiales. */
    @Override
    public boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes,
                                     List<Integer> codigosNovedades) {
        boolean tieneNovedadEspecial = codigosNovedades != null && codigosNovedades.stream()
                .anyMatch(codigoId -> CodigoNovedadReglas.AGUINALDO.coincideCon(codigoId)
                        || CodigoNovedadReglas.AGUINALDO_ETEC.coincideCon(codigoId)
                        || CodigoNovedadReglas.VACACIONES.coincideCon(codigoId));
        if (tieneNovedadEspecial) {
            return true;
        }
        return cargosActivosGateway.tieneCargosActivos(legajoId, anho, mes)
                || cargosClaseGateway.tieneCargosConClase(legajoId, anho, mes);
    }

    /** RN-02: sin control del período no se puede liquidar ni generar cargos. */
    @Override
    public boolean hayControl(Integer anho, Integer mes) {
        return controlPeriodoGateway.existePeriodo(anho, mes);
    }

    @Override
    public List<Integer> codigosNovedades(Long legajoId, Integer anho, Integer mes) {
        return novedadesGateway.codigosPorLegajo(legajoId, anho, mes);
    }

    private boolean esBajaNoLiquida(Integer estado, String liquida) {
        return estado != null && estado == ESTADO_BAJA && LIQUIDA_NO.equals(liquida);
    }

    private boolean esActivoLiquida(Integer estado, String liquida) {
        return estado != null && estado == ESTADO_ACTIVO && LIQUIDA_SI.equals(liquida);
    }

    private boolean esLiquidadaActiva(Integer estado, String liquida) {
        return estado != null && estado == ESTADO_ACTIVO && LIQUIDA_SI.equals(liquida);
    }

    private boolean esBajaLiquidada(Integer estado, String liquida) {
        return estado != null && estado == ESTADO_BAJA && LIQUIDA_SI.equals(liquida);
    }
}
