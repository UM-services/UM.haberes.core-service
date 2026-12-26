package um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.adapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LiquidacionLegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.PersonaLegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoRepository;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.entity.LegajoBancoEntity;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.repository.JpaLegajoBancoRepository;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class JpaLegajoBancoRepositoryAdapter implements LegajoBancoRepository {
    private final JpaLegajoBancoRepository repository;
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;
    private final GetLiquidacionesByLegajoIdsAndPeriodoUseCase liquidacionesUseCase;

    @Override public List<LegajoBanco> findAllByLegajoIdOrderByAnhoDescMesDescCbuAsc(Long legajoId) {
        return toDomains(repository.findAllByLegajoIdOrderByAnhoDescMesDescCbuAsc(legajoId));
    }
    @Override public List<LegajoBanco> findAllByLegajoIdAndAnhoAndMesAndCbuLike(Long legajoId, Integer anho, Integer mes, String cbu) {
        return toDomains(repository.findAllByLegajoIdAndAnhoAndMesAndCbuLike(legajoId, anho, mes, cbu));
    }
    @Override public List<LegajoBanco> findAllByLegajoIdAndAnhoAndMesAndCbuNotLike(Long legajoId, Integer anho, Integer mes, String cbu) {
        return toDomains(repository.findAllByLegajoIdAndAnhoAndMesAndCbuNotLike(legajoId, anho, mes, cbu));
    }
    @Override public List<LegajoBanco> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return toDomains(repository.findAllByAnhoAndMes(anho, mes));
    }
    @Override public List<LegajoBanco> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes));
    }
    @Override public List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }
    @Override public List<LegajoBanco> findHistorialBasicoByLegajoIds(List<Long> legajoIds) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInOrderByLegajoIdAscAnhoDescMesDescLegajoBancoIdAsc(legajoIds).stream()
                .map(e -> LegajoBanco.builder().legajoBancoId(e.getLegajoBancoId()).legajoId(e.getLegajoId())
                        .anho(e.getAnho()).mes(e.getMes()).cbu(e.getCbu()).fijo(e.getFijo())
                        .porcentaje(e.getPorcentaje()).resto(e.getResto()).acreditado(e.getAcreditado())
                        .created(e.getCreated()).updated(e.getUpdated()).build())
                .toList();
    }
    @Override public List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndCbuLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMesAndCbuLike(legajoIds, anho, mes, cbu));
    }
    @Override public List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(legajoIds, anho, mes, cbu));
    }
    @Override public Optional<LegajoBanco> findByLegajoIdAndAnhoAndMesAndResto(Long legajoId, Integer anho, Integer mes, Byte resto) {
        return repository.findByLegajoIdAndAnhoAndMesAndResto(legajoId, anho, mes, resto).map(e -> toDomains(List.of(e)).getFirst());
    }
    @Override public List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndResto(List<Long> legajoIds, Integer anho, Integer mes, Byte resto) {
        return toDomains(repository.findAllByLegajoIdInAndAnhoAndMesAndResto(legajoIds, anho, mes, resto));
    }
    @Override public Optional<LegajoBanco> findByLegajoBancoId(Long legajoBancoId) {
        return repository.findByLegajoBancoId(legajoBancoId).map(e -> toDomains(List.of(e)).getFirst());
    }
    @Override public Optional<LegajoBanco> findTopByLegajoIdOrderByAnhoDescMesDesc(Long legajoId) {
        return repository.findTopByLegajoIdOrderByAnhoDescMesDesc(legajoId).map(e -> toDomains(List.of(e)).getFirst());
    }
    @Override public Optional<LegajoBanco> findByLegajoIdAndAnhoAndMesAndCbu(Long legajoId, Integer anho, Integer mes, String cbu) {
        return repository.findByLegajoIdAndAnhoAndMesAndCbu(legajoId, anho, mes, cbu).map(e -> toDomains(List.of(e)).getFirst());
    }
    @Override public void deleteAllByAnhoAndMes(Integer anho, Integer mes) { repository.deleteAllByAnhoAndMes(anho, mes); }
    @Override public void deleteByLegajoBancoId(Long legajoBancoId) { repository.deleteByLegajoBancoId(legajoBancoId); }
    @Override public LegajoBanco save(LegajoBanco legajoBanco) {
        LegajoBancoEntity saved = repository.save(toEntity(legajoBanco));
        return toDomains(List.of(saved)).getFirst();
    }

    private List<LegajoBanco> toDomains(List<LegajoBancoEntity> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        var legajoIds = entities.stream().map(LegajoBancoEntity::getLegajoId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, PersonaLegajoBanco> personas = personaUseCase.findByLegajoIds(legajoIds).stream().map(p -> PersonaLegajoBanco.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida()).estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId()).salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).created(p.getCreated()).updated(p.getUpdated()).build())
                .collect(Collectors.toMap(PersonaLegajoBanco::getLegajoId, Function.identity(), (a, b) -> a));
        Map<String, List<LegajoBancoEntity>> porPeriodo = entities.stream().collect(Collectors.groupingBy(e -> e.getAnho() + "." + e.getMes()));
        Map<String, Map<Long, LiquidacionLegajoBanco>> liquis = new HashMap<>();
        for (var entry : porPeriodo.entrySet()) {
            var first = entry.getValue().getFirst();
            var ids = entry.getValue().stream().map(LegajoBancoEntity::getLegajoId).filter(java.util.Objects::nonNull).distinct().toList();
            liquis.put(entry.getKey(), liquidacionesUseCase.getLiquidacionesByLegajoIdsAndPeriodo(ids, first.getAnho(), first.getMes()).stream()
                    .map(l -> LiquidacionLegajoBanco.builder().liquidacionId(l.getLiquidacionId()).legajoId(l.getLegajoId())
                            .anho(l.getAnho()).mes(l.getMes()).fechaLiquidacion(l.getFechaLiquidacion())
                            .fechaAcreditacion(l.getFechaAcreditacion()).dependenciaId(l.getDependenciaId()).salida(l.getSalida())
                            .totalRemunerativo(l.getTotalRemunerativo()).totalNoRemunerativo(l.getTotalNoRemunerativo())
                            .totalDeduccion(l.getTotalDeduccion()).totalNeto(l.getTotalNeto()).bloqueado(l.getBloqueado())
                            .estado(l.getEstado()).liquida(l.getLiquida()).created(l.getCreated()).updated(l.getUpdated()).build())
                    .collect(Collectors.toMap(LiquidacionLegajoBanco::getLegajoId, Function.identity(), (a, b) -> a)));
        }
        return entities.stream().map(e -> {
            String key = e.getAnho() + "." + e.getMes();
            return LegajoBanco.builder().legajoBancoId(e.getLegajoBancoId()).legajoId(e.getLegajoId())
                    .anho(e.getAnho()).mes(e.getMes()).cbu(e.getCbu()).fijo(e.getFijo()).porcentaje(e.getPorcentaje())
                    .resto(e.getResto()).acreditado(e.getAcreditado()).persona(personas.get(e.getLegajoId()))
                    .liquidacion(liquis.getOrDefault(key, Map.of()).get(e.getLegajoId()))
                    .created(e.getCreated()).updated(e.getUpdated()).build();
        }).toList();
    }

    private LegajoBancoEntity toEntity(LegajoBanco d) {
        LegajoBancoEntity e = new LegajoBancoEntity();
        e.setLegajoBancoId(d.getLegajoBancoId());
        e.setLegajoId(d.getLegajoId());
        e.setAnho(d.getAnho());
        e.setMes(d.getMes());
        e.setCbu(d.getCbu());
        e.setFijo(d.getFijo());
        e.setPorcentaje(d.getPorcentaje());
        e.setResto(d.getResto());
        e.setAcreditado(d.getAcreditado());
        return e;
    }
}
