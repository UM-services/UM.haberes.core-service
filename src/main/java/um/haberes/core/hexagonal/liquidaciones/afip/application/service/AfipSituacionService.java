package um.haberes.core.hexagonal.liquidaciones.afip.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.application.exception.AfipSituacionException;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.AfipSituacion;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.in.GetAfipSituacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.AfipSituacionRepository;

@Service
@RequiredArgsConstructor
public class AfipSituacionService implements GetAfipSituacionUseCase {
    private final AfipSituacionRepository repository;

    @Override public List<AfipSituacion> findAll() { return repository.findAll(); }
    @Override public AfipSituacion findByAfipSituacionId(Integer id) {
        return repository.findByAfipSituacionId(id).orElseThrow(() -> new AfipSituacionException(id));
    }
}
