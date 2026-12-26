package um.haberes.core.hexagonal.etec.asignacion_cargo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.model.EtecAsignacionCargo;
import um.haberes.core.hexagonal.etec.asignacion_cargo.infrastructure.persistence.entity.EtecAsignacionCargoEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class EtecAsignacionCargoMapper {

    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetCategoriaByCategoriaIdUseCase categoriaUseCase;

    public EtecAsignacionCargoEntity toEntity(EtecAsignacionCargo domain) {
        if (domain == null) {
            return null;
        }
        EtecAsignacionCargoEntity entity = new EtecAsignacionCargoEntity();
        entity.setAsignacionCargoId(domain.getAsignacionCargoId());
        entity.setLegajoId(domain.getLegajoId());
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setHorasCargo(domain.getHorasCargo());
        entity.setVecesBasicoMaestroGrado(domain.getVecesBasicoMaestroGrado());
        entity.setDependenciaId(domain.getDependenciaId());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setFechaBaja(domain.getFechaBaja());
        entity.setObservaciones(domain.getObservaciones());
        return entity;
    }

    public EtecAsignacionCargo toDomain(EtecAsignacionCargoEntity entity) {
        if (entity == null) {
            return null;
        }
        var persona = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        var dependencia = entity.getDependenciaId() == null ? null
                : dependenciaUseCase.getDependenciaById(entity.getDependenciaId()).orElse(null);
        var categoria = entity.getCategoriaId() == null ? null
                : categoriaUseCase.getCategoriaByCategoriaId(entity.getCategoriaId()).orElse(null);
        EtecAsignacionCargo.EtecAsignacionCargoBuilder builder = EtecAsignacionCargo.builder()
                .asignacionCargoId(entity.getAsignacionCargoId())
                .legajoId(entity.getLegajoId())
                .categoriaId(entity.getCategoriaId())
                .horasCargo(entity.getHorasCargo())
                .vecesBasicoMaestroGrado(entity.getVecesBasicoMaestroGrado())
                .dependenciaId(entity.getDependenciaId())
                .fechaAlta(entity.getFechaAlta())
                .fechaBaja(entity.getFechaBaja())
                .observaciones(entity.getObservaciones());
        if (categoria != null) {
            builder.categoriaNombre(categoria.getNombre());
        }
        if (dependencia != null) {
            builder.dependenciaNombre(dependencia.getNombre());
        }
        if (persona != null) {
            builder.personaApellido(persona.getApellido());
            builder.personaNombre(persona.getNombre());
        }
        return builder.build();
    }
}
