package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.entity.EmpresaEntity;

@Repository
public interface JpaEmpresaRepository extends JpaRepository<EmpresaEntity, Long> {

    Optional<EmpresaEntity> findFirstByActivoOrderByEmpresaIdAsc(Byte activo);

    Optional<EmpresaEntity> findTopByOrderByEmpresaIdAsc();

    Optional<EmpresaEntity> findByEmpresaId(Long empresaId);

    Optional<EmpresaEntity> findByCuit(String cuit);
}
