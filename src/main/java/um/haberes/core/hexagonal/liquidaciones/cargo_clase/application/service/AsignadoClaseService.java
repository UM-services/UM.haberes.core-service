package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.AsignadoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.AsignadoClaseRepository;

@Service
@RequiredArgsConstructor
public class AsignadoClaseService {
    private final AsignadoClaseRepository repository;

    public List<AsignadoClase> findAllAsignados(Integer dependenciaId, Long cargoClaseId) {
        return repository.findAllByDependenciaIdAndCargoClaseId(dependenciaId, cargoClaseId);
    }
}
