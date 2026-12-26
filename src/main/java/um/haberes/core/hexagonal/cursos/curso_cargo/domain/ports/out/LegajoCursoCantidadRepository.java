package um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad;

public interface LegajoCursoCantidadRepository {
    List<LegajoCursoCantidad> findAllByAnhoAndMes(Integer anho, Integer mes);
}
