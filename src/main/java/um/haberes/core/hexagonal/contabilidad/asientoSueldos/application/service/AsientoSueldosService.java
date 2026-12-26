package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException.Codigo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AdvertenciaAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoActual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoPersistido;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ContextoPropuestaSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DatosAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DiferenciaPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EjercicioPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalesSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GenerarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GetAsientoSueldosPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.LimpiarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ProponerAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosEscrituraPort;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.service.PropuestaAsientoSueldosBuilder;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosDatosGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ContableLegacyGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AcreditacionAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ItemAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.LegajoContabilidadAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LegajoContabilidadAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EjercicioView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporteView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldoView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotalView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.SeguridadSocialView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensualView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalidaView;

/**
 * Imputación masiva de haberes: propuesta, escritura, limpieza y estado del período.
 *
 * <p>Paridad con {@code frmAsiento.frm} de bonos.vb6: el concepto es {@code Sueldos MM/AAAA}, la
 * fecha contable es el último día del mes y el asiento se reemplaza completo. La propuesta se
 * delega en {@link PropuestaAsientoSueldosBuilder}, que es dominio puro.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoSueldosService implements ProponerAsientoSueldosUseCase,
        GenerarAsientoSueldosUseCase, LimpiarAsientoSueldosUseCase, GetAsientoSueldosPeriodoUseCase {

    private static final String VINCULO = "Asiento de Sueldos";

    private final AcreditacionAsientoGateway acreditacionGateway;
    private final LegajoContabilidadAsientoGateway legajoContabilidadGateway;
    private final ItemAsientoGateway itemGateway;
    private final AsientoSueldosEscrituraPort escritura;
    private final AsientoSueldosDatosGateway datosCrossSlice;
    private final ContableLegacyGateway contableCrossSlice;

    @Override
    public AsientoSueldosPropuesta proponer(Integer anho, Integer mes, BigDecimal sueldosAjustado,
            List<AsientoSueldosLinea> lineasManuales) {
        validarPeriodo(anho, mes);
        AcreditacionAsiento acreditacion = acreditacion(anho, mes);
        TotalSalidaView salida = totalSalida(anho, mes);

        List<AdvertenciaAsientoSueldos> extras = new ArrayList<>();
        Map<Integer, BigDecimal> totalesPorCodigo = new HashMap<>();
        for (TotalMensualView total : datosCrossSlice.totalesMensuales(anho, mes)) {
            if (total.codigoId() != null) {
                totalesPorCodigo.merge(total.codigoId(), nvl(total.total()), BigDecimal::add);
            }
        }

        SeguridadSocialView seguridadSocial = datosCrossSlice.seguridadSocial(anho, mes)
                .orElse(null);
        if (seguridadSocial == null) {
            extras.add(AdvertenciaAsientoSueldos.de("SIN_SEGURIDAD_SOCIAL",
                    "El período no tiene totales del Formulario 931; aportes y leyes sociales van en cero"));
        }
        BigDecimal totalAportes = seguridadSocial == null ? BigDecimal.ZERO : nvl(seguridadSocial.totalAportes());
        BigDecimal totalLeyesSociales = seguridadSocial == null ? BigDecimal.ZERO : nvl(seguridadSocial.totalLeyesSociales());

        BigDecimal sueldosOriginal = BigDecimal.ZERO;
        try {
            ImputadoTotalView imputadoTotal = datosCrossSlice.imputadoTotal(anho, mes);
            sueldosOriginal = nvl(imputadoTotal.total());
        } catch (RuntimeException e) {
            extras.add(AdvertenciaAsientoSueldos.de("SIN_IMPUTADO_TOTAL",
                    "El período no tiene total imputado; no se puede ajustar el asiento"));
        }

        List<ContextoPropuestaSueldos.SueldoImputado> sueldos = datosCrossSlice
                .imputadosSueldo(anho, mes).stream()
                .map(this::sueldo)
                .toList();
        List<ContextoPropuestaSueldos.AporteImputado> aportes = datosCrossSlice
                .imputadosAporte(anho, mes).stream()
                .map(this::aporte)
                .toList();

        OffsetDateTime fecha = fechaContable(anho, mes);
        List<AsientoSueldosLinea> existentes = lineasExistentes(fecha, acreditacion.getOrdenContable());

        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(anho, mes, sueldosOriginal,
                sueldosAjustado, nvl(salida.totalNeto()), totalAportes, totalLeyesSociales, sueldos,
                aportes, totalesPorCodigo, existentes, lineasManuales, cuentas());

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);
        if (extras.isEmpty()) {
            return propuesta;
        }
        List<AdvertenciaAsientoSueldos> advertencias = new ArrayList<>(extras);
        advertencias.addAll(propuesta.advertencias());
        return new AsientoSueldosPropuesta(propuesta.anho(), propuesta.mes(), propuesta.concepto(),
                propuesta.lineas(), propuesta.totalDebe(), propuesta.totalHaber(), propuesta.cuadra(),
                propuesta.totalSueldos(), propuesta.totalContribuciones(), advertencias);
    }

    @Override
    public AsientoSueldosResultado generar(DatosAsientoSueldos datos) {
        validarPeriodo(datos.anho(), datos.mes());
        if (datos.lineas() == null || datos.lineas().isEmpty()) {
            throw new AsientoSueldosException(Codigo.DATOS_INVALIDOS, "El asiento no tiene líneas");
        }
        AcreditacionAsiento acreditacion = acreditacion(datos.anho(), datos.mes());
        OffsetDateTime fecha = fechaContable(datos.anho(), datos.mes());
        String vinculo = vinculo(datos.anho(), datos.mes());
        String concepto = datos.concepto() == null || datos.concepto().isBlank()
                ? concepto(datos.anho(), datos.mes())
                : datos.concepto();

        AsientoPersistido persistido;
        try {
            persistido = escritura.registrar(fecha, datos.numero(), vinculo, concepto, datos.lineas());
        } catch (RuntimeException e) {
            throw new AsientoSueldosException(Codigo.ESCRITURA_FALLIDA, mensaje(e), e);
        }

        AcreditacionAsiento actualizada = AcreditacionAsiento.builder()
                .acreditacionId(acreditacion.getAcreditacionId())
                .anho(acreditacion.getAnho())
                .mes(acreditacion.getMes())
                .acreditado(acreditacion.getAcreditado())
                .limiteNovedades(acreditacion.getLimiteNovedades())
                .fechaContable(fecha)
                .ordenContable(persistido.orden())
                .sueldosOriginal(datos.sueldosOriginal() == null
                        ? acreditacion.getSueldosOriginal()
                        : datos.sueldosOriginal())
                .sueldosAjustados(datos.sueldosAjustado() == null
                        ? acreditacion.getSueldosAjustados()
                        : datos.sueldosAjustado())
                .contribucionesPatronales(datos.contribucionesPatronales() == null
                        ? acreditacion.getContribucionesPatronales()
                        : datos.contribucionesPatronales())
                .build();
        try {
            acreditacionGateway.actualizar(actualizada);
        } catch (RuntimeException e) {
            log.error("No se pudo actualizar la acreditación {}; se revierte el asiento {}", datos.anho() + "/"
                    + datos.mes(), persistido.orden(), e);
            try {
                escritura.eliminar(fecha, persistido.orden());
            } catch (RuntimeException compensacion) {
                throw new AsientoSueldosException(Codigo.COMPENSACION_FALLIDA,
                        "El asiento " + persistido.orden() + " quedó guardado pero la acreditación no se pudo "
                                + "actualizar, y la compensación falló. Verificar y reintentar",
                        compensacion);
            }
            throw new AsientoSueldosException(Codigo.ESCRITURA_FALLIDA,
                    "No se pudo actualizar la acreditación; el asiento se revirtió", e);
        }

        return new AsientoSueldosResultado(datos.anho(), datos.mes(), persistido.fecha(), persistido.orden(),
                persistido.vinculo(), persistido.lineas(), persistido.totalDebe(), persistido.totalHaber(),
                persistido.cuadra(), List.of());
    }

    @Override
    public void borrarAsiento(Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        AcreditacionAsiento acreditacion = acreditacion(anho, mes);
        if (acreditacion.getOrdenContable() == null || acreditacion.getOrdenContable() <= 0) {
            throw new AsientoSueldosException(Codigo.ASIENTO_INEXISTENTE,
                    "El período no tiene un asiento de sueldos para borrar");
        }
        try {
            escritura.eliminar(fechaContable(anho, mes), acreditacion.getOrdenContable());
        } catch (RuntimeException e) {
            throw new AsientoSueldosException(Codigo.ESCRITURA_FALLIDA, mensaje(e), e);
        }
    }

    @Override
    public int borrarImputaciones(Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        List<LegajoContabilidadAsiento> diferencias = legajoContabilidadGateway.diferenciasPorPeriodo(anho, mes);
        contableCrossSlice.eliminarImputacionesPorPeriodo(anho, mes);
        for (LegajoContabilidadAsiento diferencia : diferencias) {
            legajoContabilidadGateway.eliminar(diferencia.getLegajoContabilidadId());
        }
        return diferencias.size();
    }

    @Override
    public AsientoSueldosPeriodo getPeriodo(Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        AcreditacionAsiento acreditacion = acreditacionOpcional(anho, mes);
        TotalSalidaView salida = totalSalidaOpcional(anho, mes);
        ImputadoTotalView imputadoTotal = imputadoTotalOpcional(anho, mes);
        SeguridadSocialView seguridadSocial = datosCrossSlice.seguridadSocial(anho, mes)
                .orElse(null);

        TotalesSueldos totales = new TotalesSueldos(
                salida == null ? BigDecimal.ZERO : nvl(salida.totalRemunerativo()),
                salida == null ? BigDecimal.ZERO : nvl(salida.totalNoRemunerativo()),
                salida == null ? BigDecimal.ZERO : nvl(salida.totalNeto()),
                imputadoTotal == null ? BigDecimal.ZERO : nvl(imputadoTotal.total()),
                seguridadSocial == null ? BigDecimal.ZERO : nvl(seguridadSocial.totalAportes()),
                seguridadSocial == null ? BigDecimal.ZERO : nvl(seguridadSocial.totalLeyesSociales()));

        return new AsientoSueldosPeriodo(anho, mes,
                acreditacion == null ? null : acreditacion(acreditacion),
                totales,
                ejercicio(anho, mes),
                asientoActual(anho, mes, acreditacion),
                diferencias(anho, mes));
    }

    private AcreditacionPeriodo acreditacion(AcreditacionAsiento acreditacion) {
        return new AcreditacionPeriodo(acreditacion.getAcreditacionId(),
                acreditacion.getFechaContable() == null ? null : acreditacion.getFechaContable().toLocalDate(),
                acreditacion.getOrdenContable(), nvl(acreditacion.getSueldosOriginal()),
                nvl(acreditacion.getSueldosAjustados()), nvl(acreditacion.getContribucionesPatronales()));
    }

    private AsientoActual asientoActual(Integer anho, Integer mes, AcreditacionAsiento acreditacion) {
        if (acreditacion == null || acreditacion.getOrdenContable() == null
                || acreditacion.getOrdenContable() <= 0) {
            return null;
        }
        OffsetDateTime fecha = fechaContable(anho, mes);
        try {
            AsientoPersistido persistido = escritura.consultar(fecha, acreditacion.getOrdenContable());
            return new AsientoActual(persistido.fecha(), persistido.orden(), persistido.lineas(),
                    persistido.totalDebe(), persistido.totalHaber(), persistido.cuadra());
        } catch (RuntimeException e) {
            log.debug("El período {}/{} apunta al asiento {} que no existe", anho, mes,
                    acreditacion.getOrdenContable());
            return null;
        }
    }

    private List<DiferenciaPeriodo> diferencias(Integer anho, Integer mes) {
        List<DiferenciaPeriodo> resultado = new ArrayList<>();
        BigDecimal acumulado = BigDecimal.ZERO;
        for (LegajoContabilidadAsiento legajo : legajoContabilidadGateway.diferenciasPorPeriodo(anho, mes)) {
            // Paridad (D3.c): el legacy pisa el código 96 con el 97 y termina usando sólo el 96.
            BigDecimal item96 = importeItem(legajo.getLegajoId(), anho, mes, 96);
            BigDecimal diferencia = item96
                    .subtract(nvl(legajo.getRemunerativo()))
                    .subtract(nvl(legajo.getNoRemunerativo()));
            acumulado = acumulado.add(diferencia);
            resultado.add(new DiferenciaPeriodo(legajo.getLegajoId(), diferencia, acumulado));
        }
        return resultado;
    }

    private BigDecimal importeItem(Long legajoId, Integer anho, Integer mes, Integer codigoId) {
        try {
            return itemGateway.importePorLegajoYCodigos(legajoId, anho, mes, List.of(codigoId))
                    .orElse(BigDecimal.ZERO);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    private EjercicioPeriodo ejercicio(Integer anho, Integer mes) {
        try {
            EjercicioView ejercicio = datosCrossSlice.ejercicio(anho, mes);
            if (ejercicio == null) {
                return null;
            }
            return new EjercicioPeriodo(
                    ejercicio.fechaInicio() == null ? null : ejercicio.fechaInicio().toLocalDate(),
                    ejercicio.fechaFinal() == null ? null : ejercicio.fechaFinal().toLocalDate());
        } catch (RuntimeException e) {
            log.debug("No hay ejercicio para {}/{}", anho, mes);
            return null;
        }
    }

    private List<AsientoSueldosLinea> lineasExistentes(OffsetDateTime fecha, Integer orden) {
        if (orden == null || orden <= 0) {
            return List.of();
        }
        try {
            return escritura.consultar(fecha, orden).lineas();
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    private Map<BigDecimal, String> cuentas() {
        try {
            return datosCrossSlice.cuentas();
        } catch (RuntimeException e) {
            log.warn("No se pudo leer el plan de cuentas: {}", e.getMessage());
            return Map.of();
        }
    }

    private AcreditacionAsiento acreditacion(Integer anho, Integer mes) {
        return acreditacionGateway.porPeriodo(anho, mes)
                .orElseThrow(() -> new AsientoSueldosException(Codigo.SIN_ACREDITACION,
                        "El período " + String.format("%02d", mes) + "/" + anho
                                + " no tiene acreditación configurada"));
    }

    private AcreditacionAsiento acreditacionOpcional(Integer anho, Integer mes) {
        return acreditacionGateway.porPeriodo(anho, mes).orElse(null);
    }

    private TotalSalidaView totalSalida(Integer anho, Integer mes) {
        try {
            return datosCrossSlice.totalSalida(anho, mes);
        } catch (RuntimeException e) {
            throw new AsientoSueldosException(Codigo.SIN_TOTALES,
                    "El período " + String.format("%02d", mes) + "/" + anho + " no tiene totales de salida");
        }
    }

    private TotalSalidaView totalSalidaOpcional(Integer anho, Integer mes) {
        try {
            return datosCrossSlice.totalSalida(anho, mes);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private ImputadoTotalView imputadoTotalOpcional(Integer anho, Integer mes) {
        try {
            return datosCrossSlice.imputadoTotal(anho, mes);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private ContextoPropuestaSueldos.SueldoImputado sueldo(ImputadoSueldoView sueldo) {
        return new ContextoPropuestaSueldos.SueldoImputado(sueldo.cuentaSueldos(),
                nvl(sueldo.totalImputado()));
    }

    private ContextoPropuestaSueldos.AporteImputado aporte(ImputadoAporteView aporte) {
        return new ContextoPropuestaSueldos.AporteImputado(aporte.cuentaAportes(),
                nvl(aporte.porcentajeImputado()));
    }

    private static OffsetDateTime fechaContable(Integer anho, Integer mes) {
        return OffsetDateTime.of(anho, mes, 1, 0, 0, 0, 0, ZoneOffset.UTC)
                .plusMonths(1).minusDays(1);
    }

    private static String vinculo(Integer anho, Integer mes) {
        return VINCULO + " " + String.format("%02d", mes) + "/" + anho;
    }

    private static String concepto(Integer anho, Integer mes) {
        return "Sueldos " + String.format("%02d", mes) + "/" + anho;
    }

    private static void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || anho < 2000 || anho > 2100 || mes == null || mes < 1 || mes > 12) {
            throw new AsientoSueldosException(Codigo.DATOS_INVALIDOS, "Período inválido");
        }
    }

    private static String mensaje(Throwable e) {
        String mensaje = e.getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            return e.getClass().getSimpleName();
        }
        int corte = mensaje.indexOf('\n');
        return corte > 0 ? mensaje.substring(0, corte) : mensaje;
    }

    private static BigDecimal nvl(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
