package um.haberes.core.hexagonal.liquidaciones.categoria.application.service;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.ManageCategoriaPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CategoriaPeriodoRepository;

@Service
@RequiredArgsConstructor
public class CategoriaPeriodoService implements GetCategoriaPeriodoUseCase, ManageCategoriaPeriodoUseCase {
    private final CategoriaPeriodoRepository repository;

    @Override
    public List<CategoriaPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    @Override
    public List<CategoriaPeriodo> findAllByCategoriaIdsAndPeriodo(Set<Integer> categoriaIds, Integer anho, Integer mes) {
        return repository.findAllByCategoriaIdsAndPeriodo(categoriaIds, anho, mes);
    }

    @Override
    public CategoriaPeriodo findByUnique(Integer categoriaId, Integer anho, Integer mes) {
        return repository.findByUnique(categoriaId, anho, mes);
    }

    @Override
    public CategoriaPeriodo add(CategoriaPeriodo categoriaPeriodo) {
        return repository.add(categoriaPeriodo);
    }

    @Override
    public CategoriaPeriodo update(CategoriaPeriodo categoriaPeriodo, Long categoriaPeriodoId) {
        return repository.update(categoriaPeriodo, categoriaPeriodoId);
    }

    @Override
    @Transactional
    public List<CategoriaPeriodo> saveAll(List<CategoriaPeriodo> categoriaPeriodos) {
        return repository.saveAll(categoriaPeriodos);
    }
}
