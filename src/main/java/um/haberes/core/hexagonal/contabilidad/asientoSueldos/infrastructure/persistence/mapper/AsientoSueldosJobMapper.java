package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.AsientoSueldosJobEntity;

@Component
public class AsientoSueldosJobMapper {

    public AsientoSueldosJob toDomain(AsientoSueldosJobEntity entity) {
        if (entity == null) {
            return null;
        }
        return AsientoSueldosJob.builder()
                .jobId(entity.getJobId())
                .estado(entity.getEstado())
                .etapa(entity.getEtapa())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .totalLegajos(entity.getTotalLegajos())
                .procesados(entity.getProcesados())
                .erroresJson(entity.getErroresJson())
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

    public AsientoSueldosJobEntity toEntity(AsientoSueldosJob domain) {
        if (domain == null) {
            return null;
        }
        AsientoSueldosJobEntity entity = AsientoSueldosJobEntity.builder()
                .jobId(domain.getJobId())
                .estado(domain.getEstado())
                .etapa(domain.getEtapa())
                .anho(domain.getAnho() == null ? 0 : domain.getAnho())
                .mes(domain.getMes() == null ? 0 : domain.getMes())
                .totalLegajos(domain.getTotalLegajos())
                .procesados(domain.getProcesados())
                .erroresJson(domain.getErroresJson())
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
}
