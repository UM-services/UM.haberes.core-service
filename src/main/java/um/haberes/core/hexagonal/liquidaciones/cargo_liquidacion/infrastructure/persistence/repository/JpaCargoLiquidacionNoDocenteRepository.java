package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionNoDocenteEntity;

@Repository
public interface JpaCargoLiquidacionNoDocenteRepository extends JpaRepository<CargoLiquidacionNoDocenteEntity, String> {
    List<CargoLiquidacionNoDocenteEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
