package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;

public interface ClaseRepository {
    List<Clase> findAll();
    Optional<Clase> findLast();
    Optional<Clase> findByClaseId(Integer claseId);
    List<Clase> findAllByClaseIds(List<Integer> claseIds);
    Clase save(Clase clase);
    void deleteById(Integer claseId);
}
