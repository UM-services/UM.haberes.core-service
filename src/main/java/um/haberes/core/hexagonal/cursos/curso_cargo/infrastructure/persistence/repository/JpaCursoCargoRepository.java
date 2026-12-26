package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity.CursoCargoEntity;

@Repository
public interface JpaCursoCargoRepository extends JpaRepository<CursoCargoEntity, Long> {

    List<CursoCargoEntity> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);

    List<CursoCargoEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);

    List<CursoCargoEntity> findAllByLegajoIdAndAnhoAndMesAndDesarraigo(Long legajoId, Integer anho, Integer mes,
                                                                 Byte desarraigo);

    List<CursoCargoEntity> findAllByLegajoIdAndAnhoAndMesAndCargoTipoId(Long legajoId, Integer anho,
                                                                  Integer mes, Integer cargoTipoId);

    List<CursoCargoEntity> findAllByCursoIdAndAnhoAndMes(Long cursoId, Integer anho, Integer mes);

    List<CursoCargoEntity> findTopByCursoId(Long cursoId);

    List<CursoCargoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);

    List<CursoCargoEntity> findTopByAnhoAndMes(Integer anho, Integer mes);

    List<CursoCargoEntity> findAllByAnhoAndMesAndDesarraigo(Integer anho, Integer mes, Byte desarraigo);

    List<CursoCargoEntity> findAllByCursoIdIn(List<Long> cursoIds);

    Optional<CursoCargoEntity> findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho,
                                                                             Integer mes, Integer cargoTipoId, Long legajoId);

    Optional<CursoCargoEntity> findByCursoCargoId(Long cursoCargoId);

    Optional<CursoCargoEntity> findByCursoIdAndAnhoAndMesAndLegajoId(Long cursoId, Integer anho, Integer mes,
                                                               Long legajoId);

    void deleteByCursoCargoId(Long cursoCargoId);

    void deleteByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho, Integer mes,
                                                               Integer cargoTipoId, Long legajoId);
}
