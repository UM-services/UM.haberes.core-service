package um.haberes.core.hexagonal.etec.presentismo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.in.GetEtecAsignacionCargoUseCase;
import um.haberes.core.hexagonal.etec.presentismo.domain.model.EtecPresentismo;
import um.haberes.core.hexagonal.etec.presentismo.infrastructure.persistence.entity.EtecPresentismoEntity;

@Component
@RequiredArgsConstructor
public class EtecPresentismoMapper {

    private final GetEtecAsignacionCargoUseCase getEtecAsignacionCargoUseCase;

    public EtecPresentismoEntity toEntity(EtecPresentismo domain) {
        if (domain == null) {
            return null;
        }
        EtecPresentismoEntity entity = new EtecPresentismoEntity();
        entity.setPresentismoId(domain.getPresentismoId());
        entity.setAsignacionCargoId(domain.getAsignacionCargoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setMotivo(domain.getMotivo());
        return entity;
    }

    public EtecPresentismo toDomain(EtecPresentismoEntity entity) {
        if (entity == null) {
            return null;
        }
        EtecPresentismo.EtecPresentismoBuilder builder = EtecPresentismo.builder()
                .presentismoId(entity.getPresentismoId())
                .asignacionCargoId(entity.getAsignacionCargoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .motivo(entity.getMotivo());
        var asignacion = entity.getAsignacionCargoId() == null ? null
                : getEtecAsignacionCargoUseCase.getById(entity.getAsignacionCargoId()).orElse(null);
        if (asignacion != null) {
            builder.legajoId(asignacion.getLegajoId())
                    .categoriaId(asignacion.getCategoriaId())
                    .dependenciaId(asignacion.getDependenciaId())
                    .categoriaNombre(asignacion.getCategoriaNombre())
                    .dependenciaNombre(asignacion.getDependenciaNombre())
                    .personaApellido(asignacion.getPersonaApellido())
                    .personaNombre(asignacion.getPersonaNombre());
        }
        return builder.build();
    }
}
