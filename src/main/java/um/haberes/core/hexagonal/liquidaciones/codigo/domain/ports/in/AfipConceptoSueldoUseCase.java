package um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldo;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldoSearch;

public interface AfipConceptoSueldoUseCase {
    AfipConceptoSueldo findByAfipConceptoSueldoId(Long afipConceptoSueldoId);
    List<AfipConceptoSueldoSearch> findAllByAsignadoAndConditions(List<String> conditions);
}
