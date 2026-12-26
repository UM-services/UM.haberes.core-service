package um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.adapter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.Cargo;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.ports.out.CargoRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.entity.CargoEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.mapper.CargoMapper;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.repository.JpaCargoRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasDocentesUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesUseCase;
import um.haberes.core.util.Periodo;

@Component
@RequiredArgsConstructor
public class JpaCargoRepositoryAdapter implements CargoRepository {

    private final JpaCargoRepository jpaCargoRepository;
    private final CargoMapper cargoMapper;
    private final GetCategoriasDocentesUseCase getCategoriasDocentesUseCase;
    private final GetCategoriasNoDocentesUseCase getCategoriasNoDocentesUseCase;

    @Override
    public Cargo save(Cargo cargo) {
        return cargoMapper.toDomain(jpaCargoRepository.save(cargoMapper.toEntity(cargo)));
    }

    @Override
    public Optional<Cargo> findByCargoId(Long cargoId) {
        return jpaCargoRepository.findByCargoId(cargoId).map(cargoMapper::toDomain);
    }

    @Override
    public List<Cargo> findAllByLegajoIdOrderByCargoIdDesc(Long legajoId) {
        return toDomainList(jpaCargoRepository.findAllByLegajoIdOrderByCargoIdDesc(legajoId));
    }

    @Override
    public List<Cargo> findAllVigentesByLegajoIdAndAnhoAndMesAndCategoriaDocente(Long legajoId, Integer anho,
            Integer mes, Byte docente) {
        List<Integer> categoriaIds = categoriaIds(getCategoriasDocentesUseCase.getCategoriasDocentes());
        if (categoriaIds.isEmpty()) {
            return List.of();
        }
        OffsetDateTime firstDay = Periodo.firstDay(anho, mes);
        OffsetDateTime lastDay = Periodo.lastDay(anho, mes);
        return toDomainList(Stream.concat(
                jpaCargoRepository.findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaIsNullAndCategoriaIdIn(
                        legajoId, firstDay, categoriaIds).stream(),
                jpaCargoRepository.findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaGreaterThanEqualAndCategoriaIdIn(
                        legajoId, firstDay, lastDay, categoriaIds).stream())
                .collect(Collectors.toList()));
    }

    @Override
    public List<Cargo> findAllVigentesByLegajoIdAndAnhoAndMesAndCategoriaNoDocente(Long legajoId, Integer anho,
            Integer mes, Byte noDocente) {
        List<Integer> categoriaIds = categoriaIds(getCategoriasNoDocentesUseCase.getCategoriasNoDocentes());
        if (categoriaIds.isEmpty()) {
            return List.of();
        }
        OffsetDateTime firstDay = Periodo.firstDay(anho, mes);
        OffsetDateTime lastDay = Periodo.lastDay(anho, mes);
        return toDomainList(Stream.concat(
                jpaCargoRepository.findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaIsNullAndCategoriaIdIn(
                        legajoId, firstDay, categoriaIds).stream(),
                jpaCargoRepository.findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaGreaterThanEqualAndCategoriaIdIn(
                        legajoId, firstDay, lastDay, categoriaIds).stream())
                .collect(Collectors.toList()));
    }

    @Override
    public void deleteByCargoId(Long cargoId) {
        jpaCargoRepository.deleteByCargoId(cargoId);
    }

    private List<Integer> categoriaIds(List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias) {
        return categorias.stream()
                .map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Cargo> toDomainList(List<CargoEntity> entities) {
        return entities.stream()
                .map(cargoMapper::toDomain)
                .collect(Collectors.toList());
    }
}
