package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.adapter;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.out.CursoCargoRepository;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity.CursoCargoEntity;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.mapper.CursoCargoMapper;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.repository.JpaCursoCargoRepository;

@Component
@RequiredArgsConstructor
public class JpaCursoCargoRepositoryAdapter implements CursoCargoRepository {

    private static final Comparator<CursoCargo> LEGAJO_ORDER = Comparator
            .comparing((CursoCargo c) -> c.getCurso() == null ? null : c.getCurso().getFacultadId(),
                    Comparator.nullsLast(Integer::compareTo))
            .thenComparing(c -> c.getCurso() == null ? null : c.getCurso().getGeograficaId(),
                    Comparator.nullsLast(Integer::compareTo))
            .thenComparing(CursoCargo::getCargoTipoId, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(c -> c.getCurso() == null ? null : c.getCurso().getNombre(),
                    Comparator.nullsLast(String::compareTo));
    private static final Comparator<CursoCargo> CURSO_ORDER = Comparator
            .comparing((CursoCargo c) -> c.getCargoTipo() == null ? null : c.getCargoTipo().getACargo(),
                    Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(CursoCargo::getCargoTipoId, Comparator.nullsLast(Integer::compareTo));
    private static final Comparator<CursoCargo> ADICIONAL_ORDER = Comparator
            .comparing(CursoCargo::getCursoCargoId, Comparator.nullsLast(Long::compareTo));

    private final JpaCursoCargoRepository jpaCursoCargoRepository;
    private final CursoCargoMapper cursoCargoMapper;

    @Override
    public CursoCargo save(CursoCargo cursoCargo) {
        return cursoCargoMapper.toDomain(jpaCursoCargoRepository.save(cursoCargoMapper.toEntity(cursoCargo)));
    }

    @Override
    public List<CursoCargo> saveAll(List<CursoCargo> cursoCargos) {
        List<CursoCargoEntity> entities = cursoCargos.stream().map(cursoCargoMapper::toEntity).toList();
        return toDomainList(jpaCursoCargoRepository.saveAll(entities));
    }

    @Override
    public Optional<CursoCargo> findByCursoCargoId(Long cursoCargoId) {
        return jpaCursoCargoRepository.findByCursoCargoId(cursoCargoId).map(cursoCargoMapper::toDomain);
    }

    @Override
    public Optional<CursoCargo> findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho,
            Integer mes, Integer cargoTipoId, Long legajoId) {
        return jpaCursoCargoRepository.findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(cursoId, anho, mes,
                cargoTipoId, legajoId).map(cursoCargoMapper::toDomain);
    }

    @Override
    public Optional<CursoCargo> findByCursoIdAndAnhoAndMesAndLegajoId(Long cursoId, Integer anho, Integer mes,
            Long legajoId) {
        return jpaCursoCargoRepository.findByCursoIdAndAnhoAndMesAndLegajoId(cursoId, anho, mes, legajoId)
                .map(cursoCargoMapper::toDomain);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return sorted(jpaCursoCargoRepository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes), LEGAJO_ORDER);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return sorted(jpaCursoCargoRepository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes), LEGAJO_ORDER);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndCursoNivelId(Long legajoId, Integer anho, Integer mes,
            Integer nivelId) {
        return filterCursos(findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes),
                curso -> Objects.equals(curso.getNivelId(), nivelId), LEGAJO_ORDER);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndCursoNivelIdIn(Long legajoId, Integer anho, Integer mes,
            List<Integer> nivelIds) {
        return filterCursos(findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes),
                curso -> nivelIds != null && nivelIds.contains(curso.getNivelId()), LEGAJO_ORDER);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndDesarraigo(Long legajoId, Integer anho, Integer mes,
            Byte desarraigo) {
        return toDomainList(jpaCursoCargoRepository.findAllByLegajoIdAndAnhoAndMesAndDesarraigo(legajoId, anho, mes,
                desarraigo));
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndCursoAdicionalCargaHoraria(Long legajoId, Integer anho,
            Integer mes, Byte adicionalCargaHoraria) {
        return filterCursos(findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes),
                curso -> Objects.equals(curso.getAdicionalCargaHoraria(), adicionalCargaHoraria), ADICIONAL_ORDER);
    }

    @Override
    public List<CursoCargo> findAllByCursoIdAndAnhoAndMes(Long cursoId, Integer anho, Integer mes) {
        return sorted(jpaCursoCargoRepository.findAllByCursoIdAndAnhoAndMes(cursoId, anho, mes), CURSO_ORDER);
    }

    @Override
    public List<CursoCargo> findTopByCursoId(Long cursoId) {
        return toDomainList(jpaCursoCargoRepository.findTopByCursoId(cursoId));
    }

    @Override
    public List<CursoCargo> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return toDomainList(jpaCursoCargoRepository.findAllByAnhoAndMes(anho, mes));
    }

    @Override
    public List<CursoCargo> findTopByAnhoAndMes(Integer anho, Integer mes) {
        return toDomainList(jpaCursoCargoRepository.findTopByAnhoAndMes(anho, mes));
    }

    @Override
    public List<CursoCargo> findAllByAnhoAndMesAndDesarraigo(Integer anho, Integer mes, Byte desarraigo) {
        return toDomainList(jpaCursoCargoRepository.findAllByAnhoAndMesAndDesarraigo(anho, mes, desarraigo));
    }

    @Override
    public List<CursoCargo> findAllByCursoIdIn(List<Long> cursoIds) {
        return toDomainList(jpaCursoCargoRepository.findAllByCursoIdIn(cursoIds));
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndCursoFacultadId(Long legajoId, Integer anho, Integer mes,
            Integer facultadId) {
        return filterCursos(toDomainList(jpaCursoCargoRepository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes)),
                curso -> Objects.equals(curso.getFacultadId(), facultadId), null);
    }

    @Override
    public List<CursoCargo> findAllByLegajoIdAndAnhoAndMesAndCargoTipoIdAndCursoFacultadIdAndCursoGeograficaIdAndCursoAnualAndCursoSemestre1AndCursoSemestre2(
            Long legajoId, Integer anho, Integer mes, Integer cargoTipoId, Integer facultadId, Integer geograficaId,
            Byte anual, Byte semestre1, Byte semestre2) {
        List<CursoCargo> base = toDomainList(jpaCursoCargoRepository
                .findAllByLegajoIdAndAnhoAndMesAndCargoTipoId(legajoId, anho, mes, cargoTipoId));
        return filterCursos(base, curso -> Objects.equals(curso.getFacultadId(), facultadId)
                && Objects.equals(curso.getGeograficaId(), geograficaId)
                && Objects.equals(curso.getAnual(), anual)
                && Objects.equals(curso.getSemestre1(), semestre1)
                && Objects.equals(curso.getSemestre2(), semestre2), null);
    }

    @Override
    public void deleteByCursoCargoId(Long cursoCargoId) {
        jpaCursoCargoRepository.deleteByCursoCargoId(cursoCargoId);
    }

    @Override
    public void deleteByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho, Integer mes,
            Integer cargoTipoId, Long legajoId) {
        jpaCursoCargoRepository.deleteByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(cursoId, anho, mes, cargoTipoId,
                legajoId);
    }

    private List<CursoCargo> filterCursos(List<CursoCargo> cargos,
            java.util.function.Predicate<CursoResumen> predicate, Comparator<CursoCargo> order) {
        List<CursoCargo> filtered = cargos.stream()
                .filter(cargo -> cargo.getCurso() != null && predicate.test(cargo.getCurso()))
                .collect(Collectors.toList());
        if (order != null) {
            filtered.sort(order);
        }
        return filtered;
    }

    private List<CursoCargo> sorted(List<CursoCargoEntity> entities, Comparator<CursoCargo> order) {
        List<CursoCargo> result = toDomainList(entities);
        result.sort(order);
        return result;
    }

    private List<CursoCargo> toDomainList(List<CursoCargoEntity> entities) {
        return entities.stream().map(cursoCargoMapper::toDomain).collect(Collectors.toList());
    }
}
