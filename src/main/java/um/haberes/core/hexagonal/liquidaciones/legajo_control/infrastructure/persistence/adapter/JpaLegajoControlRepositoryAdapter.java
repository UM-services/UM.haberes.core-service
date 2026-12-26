package um.haberes.core.hexagonal.liquidaciones.legajo_control.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.PersonaLegajoControl;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.out.LegajoControlRepository;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.infrastructure.persistence.entity.LegajoControlEntity;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.infrastructure.persistence.repository.JpaLegajoControlRepository;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class JpaLegajoControlRepositoryAdapter implements LegajoControlRepository {
    private final JpaLegajoControlRepository repository;
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;

    @Override
    public List<LegajoControl> findAllByPeriodo(Integer anho, Integer mes) {
        return toDomains(repository.findAllByAnhoAndMes(anho, mes));
    }

    @Override
    public List<LegajoControl> findAllLiquidadoByPeriodo(Integer anho, Integer mes) {
        return toDomains(repository.findAllByAnhoAndMesAndLiquidadoOrderByLegajoId(anho, mes, (byte) 1));
    }

    @Override
    public Optional<LegajoControl> findByLegajoControlId(Long legajoControlId) {
        return repository.findByLegajoControlId(legajoControlId).map(this::toDomain);
    }

    @Override
    public Optional<LegajoControl> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes).map(this::toDomain);
    }

    @Override
    public List<LegajoControl> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }

    @Override
    public LegajoControl save(LegajoControl legajoControl) {
        var saved = repository.save(toEntity(legajoControl));
        return toDomain(saved, legajoControl.getPersona());
    }

    @Override
    public List<LegajoControl> saveAll(List<LegajoControl> legajos) {
        var saved = repository.saveAll(legajos.stream().map(this::toEntity).toList());
        var byLegajoId = legajos.stream().filter(l -> l.getLegajoId() != null)
                .collect(Collectors.toMap(LegajoControl::getLegajoId, Function.identity(), (a, b) -> a));
        return saved.stream().map(e -> toDomain(e,
                byLegajoId.get(e.getLegajoId()) == null ? null : byLegajoId.get(e.getLegajoId()).getPersona())).toList();
    }

    private List<LegajoControl> toDomains(List<LegajoControlEntity> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        var legajoIds = entities.stream().map(LegajoControlEntity::getLegajoId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, PersonaLegajoControl> personas = personaUseCase.findByLegajoIds(legajoIds).stream()
                .map(s -> PersonaLegajoControl.builder()
                        .legajoId(s.getLegajoId()).documento(s.getDocumento()).apellido(s.getApellido())
                        .nombre(s.getNombre()).nacimiento(s.getNacimiento()).altaDocente(s.getAltaDocente())
                        .ajusteDocente(s.getAjusteDocente()).altaAdministrativa(s.getAltaAdministrativa())
                        .ajusteAdministrativo(s.getAjusteAdministrativo()).altaEtec(s.getAltaEtec())
                        .estadoCivil(s.getEstadoCivil()).situacionId(s.getSituacionId())
                        .reemplazoDesarraigo(s.getReemplazoDesarraigo()).mitadDesarraigo(s.getMitadDesarraigo())
                        .cuil(s.getCuil()).posgrado(s.getPosgrado()).estado(s.getEstado()).liquida(s.getLiquida())
                        .estadoAfip(s.getEstadoAfip()).dependenciaId(s.getDependenciaId()).salida(s.getSalida())
                        .obraSocial(s.getObraSocial()).actividadAfip(s.getActividadAfip())
                        .localidadAfip(s.getLocalidadAfip()).situacionAfip(s.getSituacionAfip())
                        .modeloContratacionAfip(s.getModeloContratacionAfip()).created(s.getCreated())
                        .updated(s.getUpdated()).build())
                .collect(Collectors.toMap(PersonaLegajoControl::getLegajoId, Function.identity(), (a, b) -> a));
        return entities.stream().map(e -> toDomain(e, personas.get(e.getLegajoId()))).toList();
    }

    private LegajoControl toDomain(LegajoControlEntity e) {
        PersonaLegajoControl persona = e.getLegajoId() == null ? null : personaUseCase.findByLegajoId(e.getLegajoId())
                .map(s -> PersonaLegajoControl.builder()
                        .legajoId(s.getLegajoId()).documento(s.getDocumento()).apellido(s.getApellido())
                        .nombre(s.getNombre()).nacimiento(s.getNacimiento()).altaDocente(s.getAltaDocente())
                        .ajusteDocente(s.getAjusteDocente()).altaAdministrativa(s.getAltaAdministrativa())
                        .ajusteAdministrativo(s.getAjusteAdministrativo()).altaEtec(s.getAltaEtec())
                        .estadoCivil(s.getEstadoCivil()).situacionId(s.getSituacionId())
                        .reemplazoDesarraigo(s.getReemplazoDesarraigo()).mitadDesarraigo(s.getMitadDesarraigo())
                        .cuil(s.getCuil()).posgrado(s.getPosgrado()).estado(s.getEstado()).liquida(s.getLiquida())
                        .estadoAfip(s.getEstadoAfip()).dependenciaId(s.getDependenciaId()).salida(s.getSalida())
                        .obraSocial(s.getObraSocial()).actividadAfip(s.getActividadAfip())
                        .localidadAfip(s.getLocalidadAfip()).situacionAfip(s.getSituacionAfip())
                        .modeloContratacionAfip(s.getModeloContratacionAfip()).created(s.getCreated())
                        .updated(s.getUpdated()).build()).orElse(null);
        return toDomain(e, persona);
    }

    private LegajoControl toDomain(LegajoControlEntity e, PersonaLegajoControl persona) {
        if (e == null) return null;
        return LegajoControl.builder().legajoControlId(e.getLegajoControlId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).liquidado(e.getLiquidado()).fusionado(e.getFusionado())
                .bonoEnviado(e.getBonoEnviado()).persona(persona)
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    private LegajoControlEntity toEntity(LegajoControl l) {
        LegajoControlEntity e = new LegajoControlEntity();
        e.setLegajoControlId(l.getLegajoControlId());
        e.setLegajoId(l.getLegajoId());
        e.setAnho(l.getAnho());
        e.setMes(l.getMes());
        e.setLiquidado(l.getLiquidado());
        e.setFusionado(l.getFusionado());
        e.setBonoEnviado(l.getBonoEnviado());
        return e;
    }
}
