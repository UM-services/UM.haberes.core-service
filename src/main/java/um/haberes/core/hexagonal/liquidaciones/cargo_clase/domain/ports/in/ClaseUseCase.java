package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;

public interface ClaseUseCase {
    List<Clase> findAll();
    Clase findLast();
    Clase findByClaseId(Integer claseId);
    void delete(Integer claseId);
    Clase add(Clase clase);
    Clase update(Clase clase, Integer claseId);
}
