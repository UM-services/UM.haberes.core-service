package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadUploadEntity;

@Repository
public interface JpaNovedadUploadRepository extends JpaRepository<NovedadUploadEntity, Long> {
    List<NovedadUploadEntity> findAllByAnhoAndMesAndPendiente(Integer anho, Integer mes, Byte pendiente,
            org.springframework.data.domain.Sort sort);
    void deleteAllByPendiente(Byte pendiente);
}
