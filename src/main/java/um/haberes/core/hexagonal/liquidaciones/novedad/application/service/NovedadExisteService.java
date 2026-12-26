package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadExiste;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadExisteRepository;

@Service
@RequiredArgsConstructor
public class NovedadExisteService {
    private final NovedadExisteRepository repository;

    public List<NovedadExiste> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByPeriodo(anho, mes);
    }
}
