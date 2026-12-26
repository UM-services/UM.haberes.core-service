package um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.entity.CargoEntity;

@Repository
public interface JpaCargoRepository extends JpaRepository<CargoEntity, Long> {

    List<CargoEntity> findAllByLegajoIdOrderByCargoIdDesc(Long legajoId);

    List<CargoEntity> findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaIsNullAndCategoriaIdIn(Long legajoId,
            OffsetDateTime firstDate, List<Integer> categoriaIds);

    List<CargoEntity> findAllByLegajoIdAndFechaAltaLessThanEqualAndFechaBajaGreaterThanEqualAndCategoriaIdIn(
            Long legajoId, OffsetDateTime firstDate, OffsetDateTime lastDate, List<Integer> categoriaIds);

    Optional<CargoEntity> findByCargoId(Long cargoId);

    void deleteByCargoId(Long cargoId);

}
