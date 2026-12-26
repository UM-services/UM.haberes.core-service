package um.haberes.core.hexagonal.liquidaciones.sijp.application.usecases;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ControlSijpGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ItemLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.LegajoControlSijpGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.NovedadFiscalView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.PersonaFiscalSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.application.exception.SijpException;
import um.haberes.core.hexagonal.liquidaciones.sijp.application.exception.SijpSinControlException;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ArchivoSijp;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.RegistroSijp;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.VarianteSijp;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.layout.SijpLayout;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.in.GenerarArchivoSijpUseCase;


/**
 * Genera el archivo SIJP de un período replicando {@code frmGenSIJP} del legacy.
 *
 * <p>
 * Se diferencia del legacy en tres puntos deliberados (ver {@code PLANIFICACION_SIJP_HABERES.md}):
 * la novedad de días no trabajados se busca bien (el legacy nunca la encontraba), la variante se
 * elige por parámetro y los legajos sin CUIL/persona bloquean la generación en vez de producir
 * una línea inválida.
 * </p>
 */
@Component
@RequiredArgsConstructor
public class GenerarArchivoSijpUseCaseImpl implements GenerarArchivoSijpUseCase {

    private static final int CODIGO_TOTAL_REMUNERATIVO = 96;
    private static final int CODIGO_TOTAL_NO_REMUNERATIVO = 97;
    private static final int CODIGO_SAC = 3;
    private static final int CODIGO_INCREMENTO_SALARIAL = 51;
    private static final int CODIGO_NOVEDAD_DIAS_NO_TRABAJADOS = 18;
    private static final int CODIGO_JUBILACION_SECUNDARIO = 70;

    private static final int TIPO_EMPLEADO_NORMAL = 1;
    private static final int TIPO_EMPLEADO_ETEC = 7;
    private static final int ACTIVIDAD_ETEC = 38;

    private static final BigDecimal DIAS_BASE = new BigDecimal("30");
    private static final BigDecimal DETRACCION_MAXIMA_NORMAL = new BigDecimal("7003.68");
    private static final String PROVINCIA_LOCALIDAD = "Mendoza-Gran Mendoza";
    private static final int MAX_LEGAJOS_EN_MENSAJE = 20;

    private final LegajoControlSijpGateway legajoControlCrossSlice;
    private final ControlSijpGateway controlCrossSlice;
    private final ItemGateway itemGateway;
    private final NovedadGateway novedadGateway;

    @Override
    public ArchivoSijp generar(Integer anho, Integer mes, VarianteSijp variante) {
        validarPeriodo(anho, mes);
        VarianteSijp varianteSegura = variante == null ? VarianteSijp.NORMAL : variante;

        ControlSijpView control = controlCrossSlice.porPeriodoSijp(anho, mes)
                .orElseThrow(() -> new SijpSinControlException(anho, mes));
        if (control.fechaHasta() == null) {
            throw new SijpException("El control del período " + anho + "/" + mes + " no tiene fecha hasta");
        }

        List<LegajoControlSijpView> legajos = legajoControlCrossSlice.liquidadosSijp(anho, mes);
        if (legajos.isEmpty()) {
            throw new SijpException("No hay legajos liquidados en el período " + anho + "/" + mes);
        }
        validarLegajos(legajos);

        Map<Long, Map<Integer, BigDecimal>> importesPorLegajo = importesPorLegajo(anho, mes);
        Map<Long, BigDecimal> novedades = novedadesDiasNoTrabajados(anho, mes);
        BigDecimal coeficiente = coeficiente(control);

        StringBuilder contenido = new StringBuilder(legajos.size() * (SijpLayout.LONGITUD_LINEA + 2));
        for (LegajoControlSijpView legajo : legajos) {
            Long legajoId = legajo.legajoId();
            Map<Integer, BigDecimal> importes = importesPorLegajo.getOrDefault(legajoId, Map.of());
            boolean aplicaEtec = tieneJubilacionSecundario(importes);
            RegistroSijp registro = construirRegistro(legajo.persona(), importes,
                    novedades.getOrDefault(legajoId, BigDecimal.ZERO), aplicaEtec, coeficiente, control,
                    varianteSegura);
            contenido.append(SijpLayout.render(registro)).append(SijpLayout.FIN_LINEA);
        }

        return ArchivoSijp.builder()
                .variante(varianteSegura)
                .nombreArchivo(nombreArchivo(anho, mes, varianteSegura))
                .contenido(contenido.toString().getBytes(SijpLayout.CHARSET_ANSI))
                .cantidad(legajos.size())
                .build();
    }

    private void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || anho < 2000 || anho > 2100) {
            throw new IllegalArgumentException("Año inválido: " + anho);
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Mes inválido: " + mes);
        }
    }

    private void validarLegajos(List<LegajoControlSijpView> legajos) {
        List<Long> sinPersona = legajos.stream()
                .filter(legajo -> legajo.persona() == null)
                .map(LegajoControlSijpView::legajoId)
                .toList();
        if (!sinPersona.isEmpty()) {
            throw new SijpException("Legajos sin persona: " + detalleLegajos(sinPersona));
        }
        List<Long> sinCuil = legajos.stream()
                .filter(legajo -> normalizarCuil(legajo.persona()) == null)
                .map(LegajoControlSijpView::legajoId)
                .toList();
        if (!sinCuil.isEmpty()) {
            throw new SijpException("Legajos sin CUIL válido (11 dígitos): " + detalleLegajos(sinCuil));
        }
    }

    private Map<Long, Map<Integer, BigDecimal>> importesPorLegajo(Integer anho, Integer mes) {
        Map<Long, Map<Integer, BigDecimal>> resultado = new HashMap<>();
        for (ItemLiquidacionView item : itemGateway.porPeriodo(anho, mes)) {
            if (item.legajoId() == null || item.codigoId() == null) {
                continue;
            }
            BigDecimal importe = item.importe() == null ? BigDecimal.ZERO : item.importe();
            resultado.computeIfAbsent(item.legajoId(), clave -> new HashMap<>())
                    .merge(item.codigoId(), importe, BigDecimal::add);
        }
        return resultado;
    }

    private Map<Long, BigDecimal> novedadesDiasNoTrabajados(Integer anho, Integer mes) {
        Map<Long, BigDecimal> resultado = new HashMap<>();
        for (NovedadFiscalView novedad
                : novedadGateway.porCodigo(CODIGO_NOVEDAD_DIAS_NO_TRABAJADOS, anho, mes)) {
            if (novedad.legajoId() == null || novedad.dependenciaId() != null) {
                continue;
            }
            BigDecimal importe = novedad.importe() == null ? BigDecimal.ZERO : novedad.importe();
            resultado.merge(novedad.legajoId(), importe, BigDecimal::add);
        }
        return resultado;
    }

    private boolean tieneJubilacionSecundario(Map<Integer, BigDecimal> importes) {
        return importes.getOrDefault(CODIGO_JUBILACION_SECUNDARIO, BigDecimal.ZERO)
                .compareTo(BigDecimal.ZERO) > 0;
    }

    private BigDecimal coeficiente(ControlSijpView control) {
        int mesLiquidacion = control.fechaHasta().getMonthValue();
        return mesLiquidacion == 6 || mesLiquidacion == 12 ? new BigDecimal("1.5") : BigDecimal.ONE;
    }

    private RegistroSijp construirRegistro(PersonaFiscalSijpView persona, Map<Integer, BigDecimal> items,
            BigDecimal novedad18, boolean aplicaEtec, BigDecimal coeficiente, ControlSijpView control,
            VarianteSijp variante) {

        boolean normal = variante == VarianteSijp.NORMAL;

        BigDecimal totalRemunerativo = importe(items, CODIGO_TOTAL_REMUNERATIVO);
        BigDecimal totalNoRemunerativo = importe(items, CODIGO_TOTAL_NO_REMUNERATIVO);
        BigDecimal sac = importe(items, CODIGO_SAC);
        BigDecimal incremento = importe(items, CODIGO_INCREMENTO_SALARIAL);

        BigDecimal total = normal
                ? totalRemunerativo.add(totalNoRemunerativo)
                : totalRemunerativo.subtract(incremento);

        BigDecimal maximo1 = control.maximo1sijp().multiply(coeficiente);
        BigDecimal maximo4 = control.maximo4sijp().multiply(coeficiente);
        BigDecimal maximo5 = control.maximo5sijp().multiply(coeficiente);
        BigDecimal minimo = control.minimoAporte() == null ? BigDecimal.ZERO : control.minimoAporte();
        BigDecimal piso = minimo.multiply(coeficiente);
        BigDecimal mitadMinimo = minimo.movePointLeft(1);

        BigDecimal base = normal ? totalRemunerativo : total;

        BigDecimal imponible1 = base;
        if (total.compareTo(maximo1) > 0) {
            imponible1 = maximo1;
        }

        BigDecimal imponible4 = base;
        if (total.compareTo(maximo4) > 0) {
            imponible4 = maximo4;
        }
        if (total.compareTo(piso) < 0) {
            imponible4 = piso;
        }

        BigDecimal imponible5 = base;
        if (total.compareTo(maximo5) > 0) {
            imponible5 = maximo5;
        }

        BigDecimal imponible8 = base;
        if (total.compareTo(piso) < 0) {
            imponible8 = piso;
        }

        BigDecimal detraccion;
        if (normal) {
            detraccion = totalRemunerativo.subtract(DETRACCION_MAXIMA_NORMAL).compareTo(mitadMinimo) > 0
                    ? DETRACCION_MAXIMA_NORMAL
                    : totalRemunerativo.subtract(mitadMinimo);
        } else {
            detraccion = total.subtract(minimo).compareTo(mitadMinimo) < 0
                    ? total.subtract(mitadMinimo)
                    : minimo;
        }
        if (detraccion.compareTo(BigDecimal.ZERO) < 0) {
            detraccion = BigDecimal.ZERO;
        }

        BigDecimal imponible3 = base;
        BigDecimal imponible6 = BigDecimal.ZERO;
        BigDecimal imponible7 = BigDecimal.ZERO;
        BigDecimal incrementoSalarial = normal ? incremento : BigDecimal.ZERO;
        BigDecimal conceptosNoRemunerativos = normal
                ? totalNoRemunerativo.subtract(incremento)
                : BigDecimal.ZERO;
        int tipoEmpleado = TIPO_EMPLEADO_NORMAL;
        int actividad = valor(persona.actividadAfip());

        if (!normal && aplicaEtec) {
            tipoEmpleado = TIPO_EMPLEADO_ETEC;
            actividad = ACTIVIDAD_ETEC;
            imponible1 = BigDecimal.ZERO;
            imponible3 = BigDecimal.ZERO;
            imponible6 = base;
            imponible7 = base;
            detraccion = BigDecimal.ZERO;
            incrementoSalarial = BigDecimal.ZERO;
        }

        int situacion = persona.situacionAfip();
        if (persona.estado() == 9) {
            situacion = 1;
        }

        return RegistroSijp.builder()
                .cuil(normalizarCuil(persona))
                .apellidoNombre(persona.apellidoNombre())
                .conyuge(0)
                .cantidadHijos(0)
                .codigoSituacion(situacion)
                .codigoCondicion(persona.estadoAfip())
                .codigoActividad(actividad)
                .codigoZona(valor(persona.localidadAfip()))
                .porcentajeAporteAdicionalSs(BigDecimal.ZERO)
                .codigoModalidadContratacion(valor(persona.modeloContratacionAfip()))
                .codigoObraSocial(persona.obraSocial() == null ? 0L : persona.obraSocial())
                .cantidadAdherentes(0)
                .remuneracionTotal(total)
                .remuneracionImponible1(imponible1)
                .asignacionesFamiliaresPagadas(BigDecimal.ZERO)
                .importeAporteVoluntario(BigDecimal.ZERO)
                .importeAdicionalOs(BigDecimal.ZERO)
                .importeExcedenteAportesSs(BigDecimal.ZERO)
                .importeExcedenteAportesOs(BigDecimal.ZERO)
                .provinciaLocalidad(PROVINCIA_LOCALIDAD)
                .remuneracionImponible2(base)
                .remuneracionImponible3(imponible3)
                .remuneracionImponible4(imponible4)
                .codigoSiniestrado(0)
                .marcaCorrespondeReduccion(" ")
                .capitalRecomposicionLrt(BigDecimal.ZERO)
                .tipoEmpleado(tipoEmpleado)
                .aporteAdicionalObraSocial(BigDecimal.ZERO)
                .regimen(1)
                .situacionRevista1(situacion)
                .diaInicioSituacionRevista1(1)
                .situacionRevista2(1)
                .diaInicioSituacionRevista2(0)
                .situacionRevista3(1)
                .diaInicioSituacionRevista3(0)
                .sueldoAdicionales(base.subtract(sac))
                .sac(sac)
                .horasExtras(BigDecimal.ZERO)
                .zonaDesfavorable(BigDecimal.ZERO)
                .vacaciones(BigDecimal.ZERO)
                .cantidadDiasTrabajados(DIAS_BASE.subtract(novedad18))
                .remuneracionImponible5(imponible5)
                .trabajadorConvencionado(0)
                .remuneracionImponible6(imponible6)
                .tipoOperacion(0)
                .adicionales(BigDecimal.ZERO)
                .premios(BigDecimal.ZERO)
                .remuneracion8(imponible8)
                .remuneracionImponible7(imponible7)
                .cantidadHorasExtras(0)
                .conceptosNoRemunerativos(conceptosNoRemunerativos)
                .maternidad(BigDecimal.ZERO)
                .rectificacionRemuneracion(BigDecimal.ZERO)
                .remuneracionImponible9(total)
                .contribucionTareaDiferencial(BigDecimal.ZERO)
                .horasTrabajadas(0)
                .seguroColectivoVidaObligatorio(1)
                .importeDetraccion(detraccion)
                .incrementoSalarial(incrementoSalarial)
                .remuneracionImponible11(BigDecimal.ZERO)
                .build();
    }

    private BigDecimal importe(Map<Integer, BigDecimal> items, int codigoId) {
        return items.getOrDefault(codigoId, BigDecimal.ZERO);
    }

    private String normalizarCuil(PersonaFiscalSijpView persona) {
        if (persona == null || persona.cuil() == null) {
            return null;
        }
        String digitos = persona.cuil().replaceAll("\\D", "");
        return digitos.length() == 11 ? digitos : null;
    }

    private int valor(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private String detalleLegajos(List<Long> legajos) {
        String detalle = legajos.stream()
                .limit(MAX_LEGAJOS_EN_MENSAJE)
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        return legajos.size() > MAX_LEGAJOS_EN_MENSAJE ? detalle + ", ..." : detalle;
    }

    private String nombreArchivo(Integer anho, Integer mes, VarianteSijp variante) {
        String sufijo = variante == VarianteSijp.ETEC ? "-etec" : "";
        return "sijp-" + anho + "-" + mes + sufijo + ".txt";
    }

}
