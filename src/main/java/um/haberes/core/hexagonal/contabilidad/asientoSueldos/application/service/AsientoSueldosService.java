package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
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
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.application.service.LegajoContabilidadService;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.model.LegajoContabilidad;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.application.exception.AcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.application.service.AcreditacionService;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.model.Acreditacion;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.model.SeguridadSocialEntity;
import um.haberes.core.model.extern.CuentaDto;
import um.haberes.core.model.extern.EjercicioDto;
import um.haberes.core.model.view.ImputadoAporte;
import um.haberes.core.model.view.ImputadoSueldo;
import um.haberes.core.model.view.ImputadoTotal;
import um.haberes.core.model.view.TotalMensual;
import um.haberes.core.model.view.TotalSalida;
import um.haberes.core.service.SeguridadSocialService;
import um.haberes.core.service.extern.CuentaService;
import um.haberes.core.service.extern.EjercicioService;
import um.haberes.core.service.facade.ContableService;
import um.haberes.core.service.view.ImputadoAporteService;
import um.haberes.core.service.view.ImputadoSueldoService;
import um.haberes.core.service.view.ImputadoTotalService;
import um.haberes.core.service.view.TotalMensualService;
import um.haberes.core.service.view.TotalSalidaService;
import um.haberes.core.util.Periodo;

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

    private final AcreditacionService acreditacionService;
    private final TotalSalidaService totalSalidaService;
    private final TotalMensualService totalMensualService;
    private final ImputadoSueldoService imputadoSueldoService;
    private final ImputadoAporteService imputadoAporteService;
    private final ImputadoTotalService imputadoTotalService;
    private final SeguridadSocialService seguridadSocialService;
    private final EjercicioService ejercicioService;
    private final LegajoContabilidadService legajoContabilidadService;
    private final ItemService itemService;
    private final CuentaService cuentaService;
    private final AsientoSueldosEscrituraPort escritura;
    /**
     * Servicio heredado de haberes: la generación por legajo y la limpieza del período ya están
     * implementadas y auditadas. No se duplican en el slice.
     */
    private final ContableService contableService;

    @Override
    public AsientoSueldosPropuesta proponer(Integer anho, Integer mes, BigDecimal sueldosAjustado,
            List<AsientoSueldosLinea> lineasManuales) {
        validarPeriodo(anho, mes);
        Acreditacion acreditacion = acreditacion(anho, mes);
        TotalSalida salida = totalSalida(anho, mes);

        List<AdvertenciaAsientoSueldos> extras = new ArrayList<>();
        Map<Integer, BigDecimal> totalesPorCodigo = new HashMap<>();
        for (TotalMensual total : totalMensualService.findAllByPeriodo(anho, mes)) {
            if (total.getCodigoId() != null) {
                totalesPorCodigo.merge(total.getCodigoId(), nvl(total.getTotal()), BigDecimal::add);
            }
        }

        SeguridadSocialEntity seguridadSocial = seguridadSocialService.findByUniqueOpcional(anho, mes)
                .orElse(null);
        if (seguridadSocial == null) {
            extras.add(AdvertenciaAsientoSueldos.de("SIN_SEGURIDAD_SOCIAL",
                    "El período no tiene totales del Formulario 931; aportes y leyes sociales van en cero"));
        }
        BigDecimal totalAportes = totalAportes(seguridadSocial);
        BigDecimal totalLeyesSociales = totalLeyesSociales(seguridadSocial);

        BigDecimal sueldosOriginal = BigDecimal.ZERO;
        try {
            ImputadoTotal imputadoTotal = imputadoTotalService.findByPeriodo(anho, mes);
            sueldosOriginal = nvl(imputadoTotal.getTotal());
        } catch (RuntimeException e) {
            extras.add(AdvertenciaAsientoSueldos.de("SIN_IMPUTADO_TOTAL",
                    "El período no tiene total imputado; no se puede ajustar el asiento"));
        }

        List<ContextoPropuestaSueldos.SueldoImputado> sueldos = imputadoSueldoService
                .findAllByPeriodo(anho, mes).stream()
                .map(this::sueldo)
                .toList();
        List<ContextoPropuestaSueldos.AporteImputado> aportes = imputadoAporteService
                .findAllByPeriodo(anho, mes).stream()
                .map(this::aporte)
                .toList();

        OffsetDateTime fecha = fechaContable(anho, mes);
        List<AsientoSueldosLinea> existentes = lineasExistentes(fecha, acreditacion.getOrdenContable());

        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(anho, mes, sueldosOriginal,
                sueldosAjustado, nvl(salida.getTotalNeto()), totalAportes, totalLeyesSociales, sueldos,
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
        Acreditacion acreditacion = acreditacion(datos.anho(), datos.mes());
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

        Acreditacion actualizada = Acreditacion.builder()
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
            acreditacionService.update(actualizada, acreditacion.getAcreditacionId());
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
        Acreditacion acreditacion = acreditacion(anho, mes);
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
        List<LegajoContabilidad> diferencias = legajoContabilidadService.findAllDiferenciaByPeriodo(anho, mes);
        contableService.deleteAllByPeriodo(anho, mes);
        for (LegajoContabilidad diferencia : diferencias) {
            legajoContabilidadService.delete(diferencia.getLegajoContabilidadId());
        }
        return diferencias.size();
    }

    @Override
    public AsientoSueldosPeriodo getPeriodo(Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        Acreditacion acreditacion = acreditacionOpcional(anho, mes);
        TotalSalida salida = totalSalidaOpcional(anho, mes);
        ImputadoTotal imputadoTotal = imputadoTotalOpcional(anho, mes);
        SeguridadSocialEntity seguridadSocial = seguridadSocialService.findByUniqueOpcional(anho, mes)
                .orElse(null);

        TotalesSueldos totales = new TotalesSueldos(
                salida == null ? BigDecimal.ZERO : nvl(salida.getTotalRemunerativo()),
                salida == null ? BigDecimal.ZERO : nvl(salida.getTotalNoRemunerativo()),
                salida == null ? BigDecimal.ZERO : nvl(salida.getTotalNeto()),
                imputadoTotal == null ? BigDecimal.ZERO : nvl(imputadoTotal.getTotal()),
                totalAportes(seguridadSocial),
                totalLeyesSociales(seguridadSocial));

        return new AsientoSueldosPeriodo(anho, mes,
                acreditacion == null ? null : acreditacion(acreditacion),
                totales,
                ejercicio(anho, mes),
                asientoActual(anho, mes, acreditacion),
                diferencias(anho, mes));
    }

    private AcreditacionPeriodo acreditacion(Acreditacion acreditacion) {
        return new AcreditacionPeriodo(acreditacion.getAcreditacionId(),
                acreditacion.getFechaContable() == null ? null : acreditacion.getFechaContable().toLocalDate(),
                acreditacion.getOrdenContable(), nvl(acreditacion.getSueldosOriginal()),
                nvl(acreditacion.getSueldosAjustados()), nvl(acreditacion.getContribucionesPatronales()));
    }

    private AsientoActual asientoActual(Integer anho, Integer mes, Acreditacion acreditacion) {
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
        for (LegajoContabilidad legajo : legajoContabilidadService.findAllDiferenciaByPeriodo(anho, mes)) {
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
            return itemService.getItemsByLegajoAndCodigos(legajoId, anho, mes, List.of(codigoId)).stream()
                    .findFirst()
                    .map(Item::getImporte)
                    .orElse(BigDecimal.ZERO);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    private EjercicioPeriodo ejercicio(Integer anho, Integer mes) {
        try {
            EjercicioDto ejercicio = ejercicioService.findByPeriodo(anho, mes);
            if (ejercicio == null) {
                return null;
            }
            return new EjercicioPeriodo(
                    ejercicio.getFechaInicio() == null ? null : ejercicio.getFechaInicio().toLocalDate(),
                    ejercicio.getFechaFinal() == null ? null : ejercicio.getFechaFinal().toLocalDate());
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
            Map<BigDecimal, String> cuentas = new HashMap<>();
            for (CuentaDto cuenta : cuentaService.findAll()) {
                if (cuenta.getNumeroCuenta() != null) {
                    cuentas.put(cuenta.getNumeroCuenta(), cuenta.getNombre());
                }
            }
            return cuentas;
        } catch (RuntimeException e) {
            log.warn("No se pudo leer el plan de cuentas: {}", e.getMessage());
            return Map.of();
        }
    }

    private Acreditacion acreditacion(Integer anho, Integer mes) {
        try {
            return acreditacionService.findByPeriodo(anho, mes);
        } catch (AcreditacionException e) {
            throw new AsientoSueldosException(Codigo.SIN_ACREDITACION,
                    "El período " + String.format("%02d", mes) + "/" + anho
                            + " no tiene acreditación configurada");
        }
    }

    private Acreditacion acreditacionOpcional(Integer anho, Integer mes) {
        try {
            return acreditacionService.findByPeriodo(anho, mes);
        } catch (AcreditacionException e) {
            return null;
        }
    }

    private TotalSalida totalSalida(Integer anho, Integer mes) {
        try {
            return totalSalidaService.findByPeriodo(anho, mes);
        } catch (RuntimeException e) {
            throw new AsientoSueldosException(Codigo.SIN_TOTALES,
                    "El período " + String.format("%02d", mes) + "/" + anho + " no tiene totales de salida");
        }
    }

    private TotalSalida totalSalidaOpcional(Integer anho, Integer mes) {
        try {
            return totalSalidaService.findByPeriodo(anho, mes);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private ImputadoTotal imputadoTotalOpcional(Integer anho, Integer mes) {
        try {
            return imputadoTotalService.findByPeriodo(anho, mes);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private ContextoPropuestaSueldos.SueldoImputado sueldo(ImputadoSueldo sueldo) {
        return new ContextoPropuestaSueldos.SueldoImputado(sueldo.getCuentaSueldos(),
                nvl(sueldo.getTotalImputado()));
    }

    private ContextoPropuestaSueldos.AporteImputado aporte(ImputadoAporte aporte) {
        return new ContextoPropuestaSueldos.AporteImputado(aporte.getCuentaAportes(),
                nvl(aporte.getPorcentajeImputado()));
    }

    private static BigDecimal totalAportes(SeguridadSocialEntity seguridadSocial) {
        if (seguridadSocial == null) {
            return BigDecimal.ZERO;
        }
        return nvl(seguridadSocial.getCc351()).add(nvl(seguridadSocial.getCc352()))
                .add(nvl(seguridadSocial.getCc312())).add(nvl(seguridadSocial.getCc028()));
    }

    private static BigDecimal totalLeyesSociales(SeguridadSocialEntity seguridadSocial) {
        if (seguridadSocial == null) {
            return BigDecimal.ZERO;
        }
        return nvl(seguridadSocial.getCc028()).add(nvl(seguridadSocial.getCc301()))
                .add(nvl(seguridadSocial.getCc302())).add(nvl(seguridadSocial.getCc312()))
                .add(nvl(seguridadSocial.getCc351())).add(nvl(seguridadSocial.getCc352()));
    }

    private static OffsetDateTime fechaContable(Integer anho, Integer mes) {
        return Periodo.lastDay(anho, mes);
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
