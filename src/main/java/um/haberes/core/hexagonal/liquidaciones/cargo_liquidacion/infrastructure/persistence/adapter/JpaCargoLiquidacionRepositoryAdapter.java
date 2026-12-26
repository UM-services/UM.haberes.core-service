package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.mapper.CargoLiquidacionMapper;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasByCategoriaIdsUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasDocentesUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciasByIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByLegajoIdsUseCase;

@Component
@RequiredArgsConstructor
public class JpaCargoLiquidacionRepositoryAdapter implements CargoLiquidacionRepository {

    private static final Sort ACTIVOS_ORDER = Sort.by("legajoId").ascending()
            .and(Sort.by("dependenciaId").ascending().and(Sort.by("categoriaId").ascending()));

    private final JpaCargoLiquidacionRepository jpaCargoLiquidacionRepository;
    private final CargoLiquidacionMapper cargoLiquidacionMapper;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetCategoriasDocentesUseCase getCategoriasDocentesUseCase;
    private final GetCategoriasNoDocentesUseCase getCategoriasNoDocentesUseCase;
    private final GetPersonasByLegajoIdsUseCase getPersonasByLegajoIdsUseCase;
    private final GetDependenciasByIdsUseCase getDependenciasByIdsUseCase;
    private final GetCategoriasByCategoriaIdsUseCase getCategoriasByCategoriaIdsUseCase;

    @Override
    public CargoLiquidacion save(CargoLiquidacion cargoLiquidacion) {
        return cargoLiquidacionMapper.toDomain(
                jpaCargoLiquidacionRepository.save(cargoLiquidacionMapper.toEntity(cargoLiquidacion)));
    }

    @Override
    public List<CargoLiquidacion> saveAll(List<CargoLiquidacion> cargos) {
        List<CargoLiquidacionEntity> entities = cargos.stream()
                .map(cargoLiquidacionMapper::toEntity)
                .collect(Collectors.toList());
        return toDomainList(jpaCargoLiquidacionRepository.saveAll(entities));
    }

    @Override
    public Optional<CargoLiquidacion> findByCargoLiquidacionId(Long cargoLiquidacionId) {
        return jpaCargoLiquidacionRepository.findByCargoLiquidacionId(cargoLiquidacionId).map(cargoLiquidacionMapper::toDomain);
    }

    @Override
    public Optional<CargoLiquidacion> findByLegajoIdAndAnhoAndMesAndCategoriaId(Long legajoId, Integer anho,
            Integer mes, Integer categoriaId) {
        return jpaCargoLiquidacionRepository.findByLegajoIdAndAnhoAndMesAndCategoriaId(legajoId, anho, mes, categoriaId)
                .map(cargoLiquidacionMapper::toDomain);
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }

    @Override
    public List<CargoLiquidacion> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByAnhoAndMes(anho, mes));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndCategoriaDocente(Long legajoId, Integer anho,
            Integer mes, Byte docente) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(
                legajoId, anho, mes, categoriaIds(getCategoriasDocentesUseCase.getCategoriasDocentes())));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndCategoriaNoDocente(Long legajoId, Integer anho,
            Integer mes, Byte noDocente) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(
                legajoId, anho, mes, categoriaIds(getCategoriasNoDocentesUseCase.getCategoriasNoDocentes())));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndDependenciaFacultadIdAndCategoriaDocente(
            Long legajoId, Integer anho, Integer mes, Integer facultadId, Byte docente) {
        return toDomainList(filtrarPorFacultad(jpaCargoLiquidacionRepository
                .findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(legajoId, anho, mes,
                        categoriaIds(getCategoriasDocentesUseCase.getCategoriasDocentes())), facultadId));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndDependenciaFacultadIdAndCategoriaNoDocente(
            Long legajoId, Integer anho, Integer mes, Integer facultadId, Byte noDocente) {
        return toDomainList(filtrarPorFacultad(jpaCargoLiquidacionRepository
                .findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(legajoId, anho, mes,
                        categoriaIds(getCategoriasNoDocentesUseCase.getCategoriasNoDocentes())), facultadId));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndCategoriaIdBetween(Long legajoId, Integer anho,
            Integer mes, Integer categoriaIdDesde, Integer categoriaIdHasta) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndCategoriaIdBetween(legajoId,
                anho, mes, categoriaIdDesde, categoriaIdHasta));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndCategoriaIdInAndCategoriaBasicoGreaterThan(Long legajoId,
            List<Integer> categoriaIds, BigDecimal basico) {
        return toDomainList(jpaCargoLiquidacionRepository
                .findAllByLegajoIdAndCategoriaIdInAndCategoriaBasicoGreaterThan(legajoId, categoriaIds, basico));
    }

    @Override
    public List<CargoLiquidacion> findAllByAnhoAndMesAndSituacion(Integer anho, Integer mes, String situacion) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByAnhoAndMesAndSituacion(anho, mes, situacion,
                ACTIVOS_ORDER));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndSituacion(Long legajoId, Integer anho, Integer mes,
            String situacion) {
        return toDomainList(
                jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndSituacion(legajoId, anho, mes,
                        situacion));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdInAndCategoriaIdInAndAnhoAndMes(List<Long> legajoIds,
            List<Integer> categoriaIds, Integer anho, Integer mes) {
        return toDomainList(jpaCargoLiquidacionRepository.findAllByLegajoIdInAndCategoriaIdInAndAnhoAndMes(legajoIds,
                categoriaIds, anho, mes));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(Long legajoId, Integer anho,
            Integer mes, List<Integer> categoriaIds) {
        return toDomainList(
                jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(legajoId, anho, mes,
                        categoriaIds));
    }

    @Override
    public List<CargoLiquidacion> findAllByLegajoIdAndAnhoAndMesAndCategoriaIdNotIn(Long legajoId, Integer anho,
            Integer mes, List<Integer> categoriaIds) {
        return toDomainList(
                jpaCargoLiquidacionRepository.findAllByLegajoIdAndAnhoAndMesAndCategoriaIdNotIn(legajoId, anho, mes,
                        categoriaIds));
    }

    @Override
    public void deleteAllByLegajoIdNotInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        jpaCargoLiquidacionRepository.deleteAllByLegajoIdNotInAndAnhoAndMes(legajoIds, anho, mes);
    }

    @Override
    public void deleteAllByLegajoIdNotInAndAnhoAndMesAndCategoriaIdNotIn(List<Long> legajoIds, Integer anho,
            Integer mes, List<Integer> categoriaIds) {
        if (categoriaIds == null || categoriaIds.isEmpty()) {
            deleteAllByLegajoIdNotInAndAnhoAndMes(legajoIds, anho, mes);
            return;
        }
        jpaCargoLiquidacionRepository.deleteAllByLegajoIdNotInAndAnhoAndMesAndCategoriaIdNotIn(legajoIds, anho,
                mes, categoriaIds);
    }

    @Override
    public void deleteAllByAnhoAndMes(Integer anho, Integer mes) {
        jpaCargoLiquidacionRepository.deleteAllByAnhoAndMes(anho, mes);
    }

    @Override
    public void deleteAllByAnhoAndMesAndCategoriaIdIn(Integer anho, Integer mes, List<Integer> categoriaIds) {
        if (categoriaIds == null || categoriaIds.isEmpty()) {
            return;
        }
        jpaCargoLiquidacionRepository.deleteAllByAnhoAndMesAndCategoriaIdIn(anho, mes, categoriaIds);
    }

    @Override
    public void deleteAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(Long legajoId, Integer anho, Integer mes,
            List<Integer> categoriaIds) {
        if (categoriaIds == null || categoriaIds.isEmpty()) {
            return;
        }
        jpaCargoLiquidacionRepository.deleteAllByLegajoIdAndAnhoAndMesAndCategoriaIdIn(legajoId, anho, mes,
                categoriaIds);
    }

    @Override
    public void deleteAllByLegajoIdAndAnhoAndMesAndSituacionAndCategoriaIdIn(Long legajoId, Integer anho, Integer mes,
            String situacion, List<Integer> categoriaIds) {
        jpaCargoLiquidacionRepository.deleteAllByLegajoIdAndAnhoAndMesAndSituacionAndCategoriaIdIn(legajoId, anho, mes,
                situacion, categoriaIds);
    }

    private List<Integer> categoriaIds(List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias) {
        return categorias.stream()
                .map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId)
                .filter(Objects::nonNull).distinct().toList();
    }

    private List<CargoLiquidacionEntity> filtrarPorFacultad(List<CargoLiquidacionEntity> entities,
            Integer facultadId) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .filter(entity -> entity.getDependenciaId() != null)
                .filter(entity -> dependenciaUseCase.getDependenciaById(entity.getDependenciaId())
                        .map(dependencia -> Objects.equals(dependencia.getFacultadId(), facultadId))
                        .orElse(false))
                .toList();
    }

    private List<CargoLiquidacion> toDomainList(List<CargoLiquidacionEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        List<Long> legajoIds = entities.stream()
                .map(CargoLiquidacionEntity::getLegajoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        var personas = legajoIds.isEmpty() ? java.util.Map.<Long, Object>of()
                : getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajoIds).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId,
                                p -> (Object) p, (a, b) -> a));
        java.util.Set<Integer> dependenciaIds = entities.stream()
                .map(CargoLiquidacionEntity::getDependenciaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        var dependencias = dependenciaIds.isEmpty() ? java.util.Map.<Integer, Object>of()
                : getDependenciasByIdsUseCase.getDependenciasByIds(dependenciaIds).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getDependenciaId,
                                d -> (Object) d, (a, b) -> a));
        java.util.Set<Integer> categoriaIds = entities.stream()
                .map(CargoLiquidacionEntity::getCategoriaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        var categorias = categoriaIds.isEmpty() ? java.util.Map.<Integer, Object>of()
                : getCategoriasByCategoriaIdsUseCase.getCategoriasByCategoriaIds(categoriaIds).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId,
                                c -> (Object) c, (a, b) -> a));
        return entities.stream()
                .map(entity -> cargoLiquidacionMapper.toDomain(entity,
                        entity.getLegajoId() == null ? null : (um.haberes.core.hexagonal.personas.persona.domain.model.Persona) personas.get(entity.getLegajoId()),
                        entity.getDependenciaId() == null ? null : (um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia) dependencias.get(entity.getDependenciaId()),
                        entity.getCategoriaId() == null ? null : (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria) categorias.get(entity.getCategoriaId())))
                .toList();
    }
}
