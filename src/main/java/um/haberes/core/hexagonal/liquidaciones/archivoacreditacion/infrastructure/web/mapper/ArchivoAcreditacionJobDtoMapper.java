package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ArchivoAcreditacionJobRequest;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ArchivoAcreditacionJobResponse;

@Component
public class ArchivoAcreditacionJobDtoMapper {

    public ArchivoAcreditacionFiltro toDomain(ArchivoAcreditacionJobRequest request) {
        return ArchivoAcreditacionFiltro.builder()
                .anho(request.getAnho())
                .mes(request.getMes())
                .fechaPago(request.getFechaPago())
                .numEnvio(request.getNumEnvio() == null ? 1 : request.getNumEnvio())
                .salida(request.getSalida() == null ? "T" : request.getSalida())
                .dependenciaId(request.getDependenciaId() == null ? 0 : request.getDependenciaId())
                .codigoId(request.getCodigoId() == null ? 0 : request.getCodigoId())
                .cci(Boolean.TRUE.equals(request.getCci()))
                .individual(false)
                .legajos(new ArrayList<>())
                .build();
    }

    public ArchivoAcreditacionJobResponse toResponse(ArchivoAcreditacionJob job, boolean contenidoDisponible) {
        return ArchivoAcreditacionJobResponse.builder()
                .jobId(job.getJobId())
                .banco(job.getBanco() == null ? null : job.getBanco().getCodigo())
                .estado(job.getEstado() == null ? null : job.getEstado().name())
                .etapa(job.getEtapa() == null ? null : job.getEtapa().name())
                .anho(job.getAnho())
                .mes(job.getMes())
                .fechaPago(job.getFechaPago())
                .numEnvio(job.getNumEnvio())
                .salida(job.getSalida())
                .dependenciaId(job.getDependenciaId())
                .codigoId(job.getCodigoId())
                .cci(job.isCci())
                .completo(job.isCompleto())
                .totalLegajos(job.getTotalLegajos())
                .procesados(job.getProcesados())
                .progreso(job.progreso())
                .cantidad(job.getCantidad())
                .total(job.getTotal())
                .nombreArchivo(job.getNombreArchivo())
                .hashSha256(job.getHashSha256())
                .mensaje(job.getMensaje())
                .contenidoDisponible(contenidoDisponible)
                .iniciado(job.getIniciado())
                .finalizado(job.getFinalizado())
                .created(job.getCreated())
                .build();
    }
}
