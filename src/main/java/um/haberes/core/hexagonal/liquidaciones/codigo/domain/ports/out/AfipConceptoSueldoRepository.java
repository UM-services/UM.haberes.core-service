package um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldo;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldoSearch;

public interface AfipConceptoSueldoRepository {
    Optional<AfipConceptoSueldo> findByAfipConceptoSueldoId(Long afipConceptoSueldoId);
    List<AfipConceptoSueldoSearch> findAllByAsignadoAndConditions(List<String> conditions);
}
