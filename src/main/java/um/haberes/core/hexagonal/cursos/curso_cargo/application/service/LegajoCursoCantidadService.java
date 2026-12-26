package um.haberes.core.hexagonal.cursos.curso_cargo.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetLegajoCursoCantidadUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.out.LegajoCursoCantidadRepository;

@Service
@RequiredArgsConstructor
public class LegajoCursoCantidadService implements GetLegajoCursoCantidadUseCase {
    private final LegajoCursoCantidadRepository repository;

    @Override
    public List<LegajoCursoCantidad> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }
}
