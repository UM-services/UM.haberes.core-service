package um.haberes.core.hexagonal.cursos.lectivo.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.cursos.lectivo.domain.model.Lectivo;

public interface LectivoRepository {
    List<Lectivo> findAll();
    List<Lectivo> findAllReverse();
    Optional<Lectivo> findByLectivoId(Integer lectivoId);
    List<Lectivo> saveAll(List<Lectivo> lectivos);
}
