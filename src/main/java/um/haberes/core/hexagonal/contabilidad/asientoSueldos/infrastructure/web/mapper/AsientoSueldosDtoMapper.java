package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AdvertenciaAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ErrorAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.InicioAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AdvertenciaAsientoSueldosResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosJobResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosLineaRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosLineaResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosPeriodoResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosPropuestaResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosResultadoResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.InicioAsientoSueldosJobResponse;

@Component
public class AsientoSueldosDtoMapper {

    public AsientoSueldosLinea toLinea(AsientoSueldosLineaRequest request) {
        BigDecimal importe = request.importe();
        return new AsientoSueldosLinea(request.numeroCuenta(), request.nombreCuenta(),
                request.debita() == null ? 0 : request.debita(), importe, request.concepto(),
                Boolean.TRUE.equals(request.ajustable()),
                request.importeOriginal() == null ? importe : request.importeOriginal());
    }

    public List<AsientoSueldosLinea> toLineas(List<AsientoSueldosLineaRequest> requests) {
        return requests == null ? List.of() : requests.stream().map(this::toLinea).toList();
    }

    public AsientoSueldosLineaResponse toResponse(AsientoSueldosLinea linea) {
        return new AsientoSueldosLineaResponse(linea.numeroCuenta(), linea.nombreCuenta(), linea.debita(),
                linea.importe(), linea.concepto(), linea.ajustable());
    }

    public List<AsientoSueldosLineaResponse> toLineasResponse(List<AsientoSueldosLinea> lineas) {
        return lineas == null ? List.of() : lineas.stream().map(this::toResponse).toList();
    }

    public AdvertenciaAsientoSueldosResponse toResponse(AdvertenciaAsientoSueldos advertencia) {
        return new AdvertenciaAsientoSueldosResponse(advertencia.codigo(), advertencia.mensaje(),
                advertencia.numeroCuenta());
    }

    public List<AdvertenciaAsientoSueldosResponse> toAdvertencias(List<AdvertenciaAsientoSueldos> advertencias) {
        return advertencias == null ? List.of() : advertencias.stream().map(this::toResponse).toList();
    }

    public AsientoSueldosPropuestaResponse toResponse(AsientoSueldosPropuesta propuesta) {
        return new AsientoSueldosPropuestaResponse(propuesta.anho(), propuesta.mes(), propuesta.concepto(),
                toLineasResponse(propuesta.lineas()), propuesta.totalDebe(), propuesta.totalHaber(),
                propuesta.cuadra(), propuesta.totalSueldos(), propuesta.totalContribuciones(),
                toAdvertencias(propuesta.advertencias()));
    }

    public AsientoSueldosResultadoResponse toResponse(AsientoSueldosResultado resultado) {
        return new AsientoSueldosResultadoResponse(resultado.anho(), resultado.mes(), resultado.fecha(),
                resultado.orden(), resultado.vinculo(), toLineasResponse(resultado.lineas()),
                resultado.totalDebe(), resultado.totalHaber(), resultado.cuadra(),
                toAdvertencias(resultado.advertencias()));
    }

    public AsientoSueldosPeriodoResponse toResponse(AsientoSueldosPeriodo periodo) {
        var acreditacion = periodo.acreditacion() == null ? null
                : new AsientoSueldosPeriodoResponse.AcreditacionPeriodoResponse(
                        periodo.acreditacion().acreditacionId(), periodo.acreditacion().fechaContable(),
                        periodo.acreditacion().ordenContable(), periodo.acreditacion().sueldosOriginal(),
                        periodo.acreditacion().sueldosAjustados(),
                        periodo.acreditacion().contribucionesPatronales());
        var totales = new AsientoSueldosPeriodoResponse.TotalesSueldosResponse(
                periodo.totales().totalRemunerativo(), periodo.totales().totalNoRemunerativo(),
                periodo.totales().totalNeto(), periodo.totales().totalImputado(),
                periodo.totales().totalAportes(), periodo.totales().totalLeyesSociales());
        var ejercicio = periodo.ejercicio() == null ? null
                : new AsientoSueldosPeriodoResponse.EjercicioPeriodoResponse(periodo.ejercicio().desde(),
                        periodo.ejercicio().hasta());
        var asiento = periodo.asiento() == null ? null
                : new AsientoSueldosPeriodoResponse.AsientoActualResponse(periodo.asiento().fecha(),
                        periodo.asiento().orden(), toLineasResponse(periodo.asiento().lineas()),
                        periodo.asiento().totalDebe(), periodo.asiento().totalHaber(),
                        periodo.asiento().cuadra());
        var diferencias = periodo.diferencias().stream()
                .map(diferencia -> new AsientoSueldosPeriodoResponse.DiferenciaPeriodoResponse(
                        diferencia.legajoId(), diferencia.diferencia(), diferencia.acumulado()))
                .toList();
        return new AsientoSueldosPeriodoResponse(periodo.anho(), periodo.mes(), acreditacion, totales,
                ejercicio, asiento, diferencias);
    }

    public AsientoSueldosJobResponse toResponse(AsientoSueldosJob job, List<ErrorAsientoSueldos> errores) {
        var erroresResponse = errores == null ? List.<AsientoSueldosJobResponse.ErrorAsientoSueldosResponse>of()
                : errores.stream()
                        .map(error -> new AsientoSueldosJobResponse.ErrorAsientoSueldosResponse(
                                error.legajoId(), error.mensaje()))
                        .toList();
        return new AsientoSueldosJobResponse(job.getJobId(),
                job.getEstado() == null ? null : job.getEstado().name(),
                job.getEtapa() == null ? null : job.getEtapa().name(),
                job.getAnho(), job.getMes(), job.getTotalLegajos(), job.getProcesados(), job.progreso(),
                erroresResponse, job.getMensaje(), job.getIntentos(), job.getIniciado(), job.getFinalizado(),
                job.getCreated(), job.getUpdated());
    }

    public InicioAsientoSueldosJobResponse toResponse(InicioAsientoSueldosJob inicio,
            List<ErrorAsientoSueldos> errores) {
        return new InicioAsientoSueldosJobResponse(inicio.iniciado(), inicio.motivo(),
                inicio.job() == null ? null : toResponse(inicio.job(), errores));
    }
}
