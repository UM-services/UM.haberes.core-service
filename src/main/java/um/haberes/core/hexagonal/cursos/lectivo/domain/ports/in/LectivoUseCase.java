package um.haberes.core.hexagonal.cursos.lectivo.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.cursos.lectivo.domain.model.Lectivo;

public interface LectivoUseCase {
    List<Lectivo> findAll();
    List<Lectivo> findAllReverse();
    Lectivo findByLectivoId(Integer lectivoId);
    List<Lectivo> saveAll(List<Lectivo> lectivos);
}
