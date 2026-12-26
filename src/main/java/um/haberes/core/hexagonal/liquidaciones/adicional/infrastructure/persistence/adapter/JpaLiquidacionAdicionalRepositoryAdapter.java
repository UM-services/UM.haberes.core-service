package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.adapter;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.DependenciaLiquidacionAdicional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.PersonaLiquidacionAdicional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.LiquidacionAdicionalRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.LiquidacionAdicionalEntity;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository.JpaLiquidacionAdicionalRepository;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciasByIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class JpaLiquidacionAdicionalRepositoryAdapter implements LiquidacionAdicionalRepository {
    private final JpaLiquidacionAdicionalRepository repository;
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetDependenciasByIdsUseCase dependenciasUseCase;

    @Override public List<LiquidacionAdicional> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes));
    }
    @Override public List<LiquidacionAdicional> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }
    @Override public List<LiquidacionAdicional> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return toDomains(repository.findAllByAnhoAndMes(anho, mes));
    }
    @Override public Optional<LiquidacionAdicional> findByLegajoIdAndAnhoAndMesAndDependenciaId(
            Long legajoId, Integer anho, Integer mes, Integer dependenciaId) {
        return repository.findByLegajoIdAndAnhoAndMesAndDependenciaId(legajoId, anho, mes, dependenciaId).map(this::toDomain);
    }
    @Override public void deleteAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        repository.deleteAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
    @Override public LiquidacionAdicional save(LiquidacionAdicional a) {
        return toDomain(repository.save(toEntity(a)), a.getPersona(), a.getDependencia());
    }

    private List<LiquidacionAdicional> toDomains(List<LiquidacionAdicionalEntity> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        Set<Long> legajoIds = entities.stream().map(LiquidacionAdicionalEntity::getLegajoId).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Set<Integer> dependenciaIds = entities.stream().map(LiquidacionAdicionalEntity::getDependenciaId).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, PersonaLiquidacionAdicional> personas = personaUseCase.findByLegajoIds(List.copyOf(legajoIds)).stream()
                .map(this::persona).collect(Collectors.toMap(PersonaLiquidacionAdicional::getLegajoId, Function.identity(), (a, b) -> a));
        Map<Integer, DependenciaLiquidacionAdicional> dependencias = dependenciaIds.isEmpty() ? Map.of()
                : dependenciasUseCase.getDependenciasByIds(dependenciaIds).stream().map(this::dependencia)
                .collect(Collectors.toMap(DependenciaLiquidacionAdicional::getDependenciaId, Function.identity(), (a, b) -> a));
        return entities.stream().map(e -> toDomain(e, personas.get(e.getLegajoId()), dependencias.get(e.getDependenciaId()))).toList();
    }

    private LiquidacionAdicional toDomain(LiquidacionAdicionalEntity e) {
        PersonaLiquidacionAdicional persona = e.getLegajoId() == null ? null
                : personaUseCase.findByLegajoId(e.getLegajoId()).map(this::persona).orElse(null);
        DependenciaLiquidacionAdicional dependencia = e.getDependenciaId() == null ? null
                : dependenciaUseCase.getDependenciaById(e.getDependenciaId()).map(this::dependencia).orElse(null);
        return toDomain(e, persona, dependencia);
    }

    private LiquidacionAdicional toDomain(LiquidacionAdicionalEntity e, PersonaLiquidacionAdicional persona,
            DependenciaLiquidacionAdicional dependencia) {
        if (e == null) return null;
        return LiquidacionAdicional.builder().liquidacionAdicionalId(e.getLiquidacionAdicionalId())
                .legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes()).dependenciaId(e.getDependenciaId())
                .adicional(e.getAdicional()).persona(persona).dependencia(dependencia)
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    private LiquidacionAdicionalEntity toEntity(LiquidacionAdicional a) {
        if (a == null) return null;
        return new LiquidacionAdicionalEntity(a.getLiquidacionAdicionalId(), a.getLegajoId(), a.getAnho(), a.getMes(),
                a.getDependenciaId(), a.getAdicional());
    }

    private PersonaLiquidacionAdicional persona(Object obj) {
        if (obj == null) return null;
        var p = (um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSnapshot) obj;
        return PersonaLiquidacionAdicional.builder().legajoId(p.getLegajoId()).documento(p.getDocumento())
                .apellido(p.getApellido()).nombre(p.getNombre()).nacimiento(p.getNacimiento())
                .altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo())
                .cuil(p.getCuil()).posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId()).salida(p.getSalida())
                .obraSocial(p.getObraSocial()).actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip())
                .situacionAfip(p.getSituacionAfip()).modeloContratacionAfip(p.getModeloContratacionAfip())
                .created(p.getCreated()).updated(p.getUpdated()).build();
    }

    private DependenciaLiquidacionAdicional dependencia(Object obj) {
        if (obj == null) return null;
        var d = (um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia) obj;
        return DependenciaLiquidacionAdicional.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .created(d.getCreated()).updated(d.getUpdated()).build();
    }
}
