package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionContenidoEntity;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionJobEntity;

@Component
public class ArchivoAcreditacionJobMapper {

    public ArchivoAcreditacionJob toDomain(ArchivoAcreditacionJobEntity entity) {
        if (entity == null) {
            return null;
        }
        return ArchivoAcreditacionJob.builder()
                .jobId(entity.getJobId())
                .banco(entity.getBanco())
                .estado(entity.getEstado())
                .etapa(entity.getEtapa())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .fechaPago(entity.getFechaPago() == null ? null : entity.getFechaPago().toLocalDate())
                .numEnvio(entity.getNumEnvio())
                .salida(entity.getSalida())
                .dependenciaId(entity.getDependenciaId())
                .codigoId(entity.getCodigoId())
                .cci(entity.isCci())
                .completo(entity.isCompleto())
                .totalLegajos(entity.getTotalLegajos())
                .procesados(entity.getProcesados())
                .cantidad(entity.getCantidad())
                .total(entity.getTotal())
                .nombreArchivo(entity.getNombreArchivo())
                .hashSha256(entity.getHashSha256())
                .rechazosJson(entity.getRechazosJson())
                .mensaje(entity.getMensaje())
                .intentos(entity.getIntentos())
                .usuarioId(entity.getUsuarioId())
                .usuarioLogin(entity.getUsuarioLogin())
                .heartbeat(entity.getHeartbeat())
                .iniciado(entity.getIniciado())
                .finalizado(entity.getFinalizado())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ArchivoAcreditacionJobEntity toEntity(ArchivoAcreditacionJob domain) {
        if (domain == null) {
            return null;
        }
        ArchivoAcreditacionJobEntity entity = ArchivoAcreditacionJobEntity.builder()
                .jobId(domain.getJobId())
                .banco(domain.getBanco())
                .estado(domain.getEstado())
                .etapa(domain.getEtapa())
                .anho(domain.getAnho() == null ? 0 : domain.getAnho())
                .mes(domain.getMes() == null ? 0 : domain.getMes())
                .fechaPago(domain.getFechaPago() == null ? null : domain.getFechaPago().atStartOfDay())
                .numEnvio(domain.getNumEnvio() == null ? 1 : domain.getNumEnvio())
                .salida(domain.getSalida() == null ? "T" : domain.getSalida())
                .dependenciaId(domain.getDependenciaId() == null ? 0 : domain.getDependenciaId())
                .codigoId(domain.getCodigoId() == null ? 0 : domain.getCodigoId())
                .cci(domain.isCci())
                .completo(domain.isCompleto())
                .totalLegajos(domain.getTotalLegajos())
                .procesados(domain.getProcesados())
                .cantidad(domain.getCantidad())
                .total(domain.getTotal())
                .nombreArchivo(domain.getNombreArchivo())
                .hashSha256(domain.getHashSha256())
                .rechazosJson(domain.getRechazosJson())
                .mensaje(domain.getMensaje())
                .intentos(domain.getIntentos())
                .usuarioId(domain.getUsuarioId())
                .usuarioLogin(domain.getUsuarioLogin())
                .heartbeat(domain.getHeartbeat())
                .iniciado(domain.getIniciado())
                .finalizado(domain.getFinalizado())
                .build();
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }

    public ContenidoArchivoAcreditacion toDomain(ArchivoAcreditacionContenidoEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ContenidoArchivoAcreditacion(entity.getNombreArchivo(), entity.getContenido(),
                entity.getHashSha256());
    }
}
