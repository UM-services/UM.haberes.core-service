package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.entity.ControlContribucionEntity;

@Repository
public interface JpaControlContribucionRepository
        extends JpaRepository<ControlContribucionEntity, Long> {

    List<ControlContribucionEntity> findAllByAnhoAndMesOrderByOrdenAscCodigoAsc(Integer anho, Integer mes);

    Optional<ControlContribucionEntity> findByAnhoAndMesAndCodigo(Integer anho, Integer mes, String codigo);

    void deleteAllByAnhoAndMes(Integer anho, Integer mes);
}
