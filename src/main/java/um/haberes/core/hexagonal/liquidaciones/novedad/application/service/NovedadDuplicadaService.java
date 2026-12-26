package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadDuplicada;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesDuplicadasUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadDuplicadaRepository;

@Service
@RequiredArgsConstructor
public class NovedadDuplicadaService implements GetNovedadesDuplicadasUseCase {
    private final NovedadDuplicadaRepository repository;

    @Override
    public List<NovedadDuplicada> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByPeriodo(anho, mes);
    }
}
