package um.haberes.core.hexagonal.liquidaciones.categoria.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.AsignadoCategoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.AsignadoCategoriaRepository;

@Service
@RequiredArgsConstructor
public class AsignadoCategoriaService {
    private final AsignadoCategoriaRepository repository;

    public List<AsignadoCategoria> findAllAsignados(Integer dependenciaId, Integer categoriaId) {
        return repository.findAllByDependenciaIdAndCategoriaId(dependenciaId, categoriaId);
    }
}
