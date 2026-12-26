package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.PersonaAntiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadEntity;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository.JpaAntiguedadRepository;

@Component
@RequiredArgsConstructor
public class JpaAntiguedadRepositoryAdapter implements AntiguedadRepository {
    private final JpaAntiguedadRepository repository;
    private final AntiguedadPersonaGateway personaGateway;

    @Override
    public List<Antiguedad> findAllByAnhoAndMes(Integer anho, Integer mes, Integer limit) {
        return toDomains(repository.findAllByAnhoAndMes(anho, mes, PageRequest.of(0, limit)));
    }

    @Override
    public Optional<Antiguedad> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes).map(this::toDomain);
    }

    @Override
    public List<Antiguedad> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }

    @Override
    public Optional<Antiguedad> findByAntiguedadId(Long antiguedadId) {
        return repository.findByAntiguedadId(antiguedadId).map(this::toDomain);
    }

    @Override
    public Antiguedad save(Antiguedad antiguedad) {
        var saved = repository.save(toEntity(antiguedad));
        return toDomain(saved, antiguedad.getPersona());
    }

    @Override
    public List<Antiguedad> saveAll(List<Antiguedad> antiguedades) {
        var saved = repository.saveAll(antiguedades.stream().map(this::toEntity).toList());
        var byLegajoId = antiguedades.stream()
                .filter(a -> a.getLegajoId() != null)
                .collect(Collectors.toMap(Antiguedad::getLegajoId, Function.identity(), (a, b) -> a));
        return saved.stream().map(e -> toDomain(e, byLegajoId.get(e.getLegajoId()) == null ? null
                : byLegajoId.get(e.getLegajoId()).getPersona())).toList();
    }

    private List<Antiguedad> toDomains(List<AntiguedadEntity> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        var legajoIds = entities.stream().map(AntiguedadEntity::getLegajoId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, PersonaAntiguedad> personas = personaGateway.findByLegajoIds(legajoIds).stream()
                .collect(Collectors.toMap(PersonaAntiguedad::getLegajoId, Function.identity(), (a, b) -> a));
        return entities.stream().map(e -> toDomain(e, personas.get(e.getLegajoId()))).toList();
    }

    private Antiguedad toDomain(AntiguedadEntity e) {
        PersonaAntiguedad persona = e.getLegajoId() == null ? null : personaGateway.findByLegajoId(e.getLegajoId()).orElse(null);
        return toDomain(e, persona);
    }

    private Antiguedad toDomain(AntiguedadEntity e, PersonaAntiguedad persona) {
        if (e == null) return null;
        return Antiguedad.builder()
                .antiguedadId(e.getAntiguedadId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .mesesDocentes(e.getMesesDocentes()).mesesAdministrativos(e.getMesesAdministrativos())
                .mesesEtec(e.getMesesEtec()).persona(persona)
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    private AntiguedadEntity toEntity(Antiguedad a) {
        AntiguedadEntity e = new AntiguedadEntity();
        e.setAntiguedadId(a.getAntiguedadId());
        e.setLegajoId(a.getLegajoId());
        e.setAnho(a.getAnho());
        e.setMes(a.getMes());
        e.setMesesDocentes(a.getMesesDocentes());
        e.setMesesAdministrativos(a.getMesesAdministrativos());
        e.setMesesEtec(a.getMesesEtec());
        return e;
    }
}
