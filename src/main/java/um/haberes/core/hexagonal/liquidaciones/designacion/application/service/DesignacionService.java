package um.haberes.core.hexagonal.liquidaciones.designacion.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.designacion.application.exception.DesignacionException;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.Designacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.GetDesignacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out.DesignacionRepository;

@Service
@RequiredArgsConstructor
public class DesignacionService implements GetDesignacionUseCase {
    private final DesignacionRepository repository;

    @Override
    public List<Designacion> findAllAsignables() {
        return repository.findAllByCategoriaIdNotNull();
    }

    @Override
    public List<Integer> categoriasAsignadas() {
        return repository.findAllByCategoriaIdNotNull().stream().map(Designacion::getCategoriaId).toList();
    }

    @Override
    public Designacion findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
            Integer designacionTipoId, Integer cargoTipoId, Byte anual, Byte semestral) {
        return repository.findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
                designacionTipoId, cargoTipoId, anual, semestral)
                .orElseThrow(() -> new DesignacionException(designacionTipoId, cargoTipoId, anual, semestral));
    }
}
