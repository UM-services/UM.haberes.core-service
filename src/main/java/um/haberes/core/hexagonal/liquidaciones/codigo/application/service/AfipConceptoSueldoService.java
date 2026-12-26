package um.haberes.core.hexagonal.liquidaciones.codigo.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.application.exception.AfipConceptoSueldoException;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldo;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldoSearch;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.AfipConceptoSueldoUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.out.AfipConceptoSueldoRepository;

@Service
@RequiredArgsConstructor
public class AfipConceptoSueldoService implements AfipConceptoSueldoUseCase {
    private final AfipConceptoSueldoRepository repository;

    @Override
    public AfipConceptoSueldo findByAfipConceptoSueldoId(Long afipConceptoSueldoId) {
        return repository.findByAfipConceptoSueldoId(afipConceptoSueldoId)
                .orElseThrow(() -> new AfipConceptoSueldoException(afipConceptoSueldoId));
    }

    @Override
    public List<AfipConceptoSueldoSearch> findAllByAsignadoAndConditions(List<String> conditions) {
        return repository.findAllByAsignadoAndConditions(conditions);
    }
}
