package um.haberes.core.hexagonal.liquidaciones.situacion.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.situacion.application.exception.SituacionException;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.model.Situacion;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.ports.in.GetSituacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.ports.out.SituacionRepository;

@Service
@RequiredArgsConstructor
public class SituacionService implements GetSituacionUseCase {
    private final SituacionRepository repository;
    @Override public List<Situacion> findAll() { return repository.findAll(); }
    @Override public Situacion findBySituacionId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new SituacionException(id));
    }
}
