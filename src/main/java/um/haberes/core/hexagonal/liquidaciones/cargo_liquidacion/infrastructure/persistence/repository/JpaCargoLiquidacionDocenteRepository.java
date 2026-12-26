package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionDocenteEntity;

@Repository
public interface JpaCargoLiquidacionDocenteRepository extends JpaRepository<CargoLiquidacionDocenteEntity, String> {
    List<CargoLiquidacionDocenteEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
