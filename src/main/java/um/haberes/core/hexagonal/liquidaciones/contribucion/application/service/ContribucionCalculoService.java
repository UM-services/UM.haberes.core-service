package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.recibo.application.config.ReciboProperties;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ContribucionCalculoException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLinea;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.model.SeguridadSocialEntity;
import um.haberes.core.model.internal.AfipContext;
import um.haberes.core.service.ControlService;
import um.haberes.core.service.SeguridadSocialService;
import um.haberes.core.service.internal.AfipContextService;

@Service
@RequiredArgsConstructor
public class ContribucionCalculoService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final LiquidacionService liquidacionService;
    private final ControlService controlService;
    private final AfipContextService afipContextService;
    private final ControlContribucionService controlContribucionService;
    private final SeguridadSocialService seguridadSocialService;
    private final ReciboProperties properties;

    public List<ContribucionLegajo> calcular(Integer anho, Integer mes, List<Long> legajoIds) {
        validarPeriodo(anho, mes);
        ControlEntity control = controlService.findByPeriodoOpcional(anho, mes)
                .orElseThrow(() -> new ContribucionCalculoException(
                        "No existe el control del período " + textoPeriodo(anho, mes)));
        List<ControlContribucion> conceptos = controlContribucionService.findAll(anho, mes).stream()
                .filter(concepto -> concepto.getActivo() != null && concepto.getActivo() == 1)
                .toList();
        if (conceptos.isEmpty()) {
            throw new ContribucionCalculoException(
                    "No hay contribuciones activas configuradas para " + textoPeriodo(anho, mes));
        }

        List<Liquidacion> liquidaciones = (legajoIds == null || legajoIds.isEmpty())
                ? liquidacionService.getLiquidacionesByPeriodo(anho, mes, 0)
                : liquidacionService.getLiquidacionesByPeriodoAndLegajoIds(anho, mes, legajoIds);

        return liquidaciones.stream()
                .map(liquidacion -> calcularLegajo(liquidacion, control, conceptos))
                .toList();
    }

    public ConciliacionContribuciones conciliar(Integer anho, Integer mes, List<Long> legajoIds) {
        List<ContribucionLegajo> legajos = calcular(anho, mes, legajoIds);
        BigDecimal totalCalculado = legajos.stream()
                .map(ContribucionLegajo::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Optional<SeguridadSocialEntity> f931 = seguridadSocialService.findByUniqueOpcional(anho, mes);
        BigDecimal totalF931 = f931.map(this::totalF931).orElse(null);
        BigDecimal tolerancia = properties.getConciliacionTolerancia();
        BigDecimal diferencia = totalF931 == null ? null
                : totalCalculado.subtract(totalF931).setScale(2, RoundingMode.HALF_UP);
        String estado = estado(totalF931, diferencia, tolerancia);
        return new ConciliacionContribuciones(anho, mes, legajos, totalCalculado, totalF931,
                diferencia, tolerancia, estado);
    }

    private ContribucionLegajo calcularLegajo(Liquidacion liquidacion, ControlEntity control,
            List<ControlContribucion> conceptos) {
        AfipContext contexto = afipContextService.makeByLegajo(liquidacion, control);
        List<ContribucionLinea> lineas = conceptos.stream()
                .map(concepto -> linea(concepto, contexto))
                .toList();
        BigDecimal total = lineas.stream()
                .map(ContribucionLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        String cuil = contexto.getCuil() != null ? contexto.getCuil()
                : liquidacion.getPersona() == null ? "" : liquidacion.getPersona().getCuil();
        String nombre = liquidacion.getPersona() == null ? ""
                : liquidacion.getPersona().getApellidoNombre();
        return new ContribucionLegajo(liquidacion.getLegajoId(), cuil, nombre,
                contexto.getBaseImponible1(), contexto.getBaseImponible5(),
                contexto.getBaseImponible8(), contexto.getBaseImponible9(), lineas, total);
    }

    private ContribucionLinea linea(ControlContribucion concepto, AfipContext contexto) {
        BigDecimal base = base(contexto, concepto.getBaseAfip());
        BigDecimal tasa = zero(concepto.getTasa());
        BigDecimal fijo = zero(concepto.getImporteFijo());
        BigDecimal importe = base.multiply(tasa).divide(CIEN, 2, RoundingMode.HALF_UP)
                .add(fijo)
                .setScale(2, RoundingMode.HALF_UP);
        return new ContribucionLinea(concepto.getCodigo(), concepto.getNombre(),
                concepto.getRubro(), concepto.getTipo(), base, tasa, fijo, importe);
    }

    private BigDecimal base(AfipContext contexto, Integer baseAfip) {
        if (baseAfip == null) {
            return BigDecimal.ZERO;
        }
        return switch (baseAfip) {
            case 1 -> zero(contexto.getBaseImponible1());
            case 4 -> zero(contexto.getBaseImponible4());
            case 5 -> zero(contexto.getBaseImponible5());
            case 8 -> zero(contexto.getBaseImponible8());
            case 9 -> zero(contexto.getBaseImponible9());
            case 10 -> zero(contexto.getBaseImponible10());
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal totalF931(SeguridadSocialEntity seguridadSocial) {
        return zero(seguridadSocial.getCc351())
                .add(zero(seguridadSocial.getCc301()))
                .add(zero(seguridadSocial.getCc352()))
                .add(zero(seguridadSocial.getCc302()))
                .add(zero(seguridadSocial.getCc312()))
                .add(zero(seguridadSocial.getCc028()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private String estado(BigDecimal totalF931, BigDecimal diferencia, BigDecimal tolerancia) {
        if (totalF931 == null || diferencia == null) {
            return "SIN_F931";
        }
        return diferencia.abs().compareTo(zero(tolerancia)) <= 0 ? "OK" : "DIFERENCIA";
    }

    private void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || anho < 2000 || anho > 2100) {
            throw new ContribucionCalculoException("El año debe estar entre 2000 y 2100");
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new ContribucionCalculoException("El mes debe estar entre 1 y 12");
        }
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String textoPeriodo(Integer anho, Integer mes) {
        return String.format("%02d/%d", mes, anho);
    }
}
