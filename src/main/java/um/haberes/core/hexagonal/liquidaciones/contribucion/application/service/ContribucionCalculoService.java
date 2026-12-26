package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.config.ContribucionProperties;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ContribucionCalculoException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in.ContribucionCalculoUseCase;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ContribucionCalculoGateway;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLinea;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucionDatos;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.LiquidacionContribucionGateway;

@Service
@RequiredArgsConstructor
public class ContribucionCalculoService implements ContribucionCalculoUseCase {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final LiquidacionContribucionGateway liquidacionGateway;
    private final ControlContribucionService controlContribucionService;
    private final ContribucionCalculoGateway contribucionCalculoGateway;
    private final ContribucionProperties properties;

    @Override
    public List<ContribucionLegajo> calcular(Integer anho, Integer mes, List<Long> legajoIds) {
        validarPeriodo(anho, mes);
        if (!contribucionCalculoGateway.existeControl(anho, mes)) {
            throw new ContribucionCalculoException(
                    "No existe el control del período " + textoPeriodo(anho, mes));
        }
        List<ControlContribucion> conceptos = controlContribucionService.findAll(anho, mes).stream()
                .filter(concepto -> concepto.getActivo() != null && concepto.getActivo() == 1)
                .toList();
        if (conceptos.isEmpty()) {
            throw new ContribucionCalculoException(
                    "No hay contribuciones activas configuradas para " + textoPeriodo(anho, mes));
        }

        List<LiquidacionContribucionDatos> liquidaciones = (legajoIds == null || legajoIds.isEmpty())
                ? liquidacionGateway.porPeriodo(anho, mes)
                : liquidacionGateway.porPeriodoYLegajos(anho, mes, legajoIds);

        List<LiquidacionContribucion> datos = liquidaciones.stream()
                .map(this::datosContribucion)
                .toList();
        List<ContribucionCalculoGateway.AfipContexto> contextos =
                contribucionCalculoGateway.contextos(anho, mes, datos);
        List<ContribucionLegajo> resultado = new ArrayList<>(liquidaciones.size());
        for (int i = 0; i < liquidaciones.size() && i < contextos.size(); i++) {
            resultado.add(calcularLegajo(liquidaciones.get(i), contextos.get(i), conceptos));
        }
        return resultado;
    }

    @Override
    public ConciliacionContribuciones conciliar(Integer anho, Integer mes, List<Long> legajoIds) {
        List<ContribucionLegajo> legajos = calcular(anho, mes, legajoIds);
        BigDecimal totalCalculado = legajos.stream()
                .map(ContribucionLegajo::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalF931 = contribucionCalculoGateway.totalF931(anho, mes);
        BigDecimal tolerancia = properties.getConciliacionTolerancia();
        BigDecimal diferencia = totalF931 == null ? null
                : totalCalculado.subtract(totalF931).setScale(2, RoundingMode.HALF_UP);
        String estado = estado(totalF931, diferencia, tolerancia);
        return new ConciliacionContribuciones(anho, mes, legajos, totalCalculado, totalF931,
                diferencia, tolerancia, estado);
    }

    private LiquidacionContribucion datosContribucion(LiquidacionContribucionDatos liquidacion) {
        if (!liquidacion.personaPresente()) {
            return new LiquidacionContribucion(liquidacion.legajoId(), liquidacion.anho(),
                    liquidacion.mes(), null, null, null, null, null, null, null, null, null,
                    null, null);
        }
        return new LiquidacionContribucion(liquidacion.legajoId(), liquidacion.anho(),
                liquidacion.mes(), liquidacion.personaId(), liquidacion.cuil(),
                liquidacion.apellido(), liquidacion.nombre(), liquidacion.estado(),
                liquidacion.estadoAfip(), liquidacion.situacionAfip(), liquidacion.actividadAfip(),
                liquidacion.localidadAfip(), liquidacion.modeloContratacionAfip(),
                liquidacion.obraSocial());
    }

    private ContribucionLegajo calcularLegajo(LiquidacionContribucionDatos liquidacion,
            ContribucionCalculoGateway.AfipContexto contexto, List<ControlContribucion> conceptos) {
        List<ContribucionLinea> lineas = conceptos.stream()
                .map(concepto -> linea(concepto, contexto))
                .toList();
        BigDecimal total = lineas.stream()
                .map(ContribucionLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        String cuil = contexto.cuil() != null ? contexto.cuil()
                : liquidacion.personaPresente() ? liquidacion.cuil() : "";
        String nombre = liquidacion.personaPresente() ? liquidacion.apellidoNombre() : "";
        return new ContribucionLegajo(liquidacion.legajoId(), cuil, nombre,
                contexto.baseImponible1(), contexto.baseImponible5(),
                contexto.baseImponible8(), contexto.baseImponible9(), lineas, total);
    }

    private ContribucionLinea linea(ControlContribucion concepto,
            ContribucionCalculoGateway.AfipContexto contexto) {
        BigDecimal base = base(contexto, concepto.getBaseAfip());
        BigDecimal tasa = zero(concepto.getTasa());
        BigDecimal fijo = zero(concepto.getImporteFijo());
        BigDecimal importe = base.multiply(tasa).divide(CIEN, 2, RoundingMode.HALF_UP)
                .add(fijo)
                .setScale(2, RoundingMode.HALF_UP);
        return new ContribucionLinea(concepto.getCodigo(), concepto.getNombre(),
                concepto.getRubro(), concepto.getTipo(), base, tasa, fijo, importe);
    }

    private BigDecimal base(ContribucionCalculoGateway.AfipContexto contexto, Integer baseAfip) {
        if (baseAfip == null) {
            return BigDecimal.ZERO;
        }
        return switch (baseAfip) {
            case 1 -> zero(contexto.baseImponible1());
            case 4 -> zero(contexto.baseImponible4());
            case 5 -> zero(contexto.baseImponible5());
            case 8 -> zero(contexto.baseImponible8());
            case 9 -> zero(contexto.baseImponible9());
            case 10 -> zero(contexto.baseImponible10());
            default -> BigDecimal.ZERO;
        };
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
