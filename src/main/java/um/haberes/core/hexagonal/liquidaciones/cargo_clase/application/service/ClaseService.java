package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception.ClaseException;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.ClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.ClaseRepository;

@Service
@RequiredArgsConstructor
public class ClaseService implements ClaseUseCase {
    private final ClaseRepository repository;
    @Override public List<Clase> findAll() { return repository.findAll(); }
    @Override public Clase findLast() { return repository.findLast().orElseThrow(ClaseException::new); }
    @Override public Clase findByClaseId(Integer claseId) { return repository.findByClaseId(claseId).orElseThrow(() -> new ClaseException(claseId)); }
    @Override public void delete(Integer claseId) { repository.deleteById(claseId); }
    @Override public Clase add(Clase clase) { return repository.save(clase); }
    @Override public Clase update(Clase newClase, Integer claseId) {
        return repository.findByClaseId(claseId).map(clase -> {
            clase.setNombre(newClase.getNombre()); clase.setValorHora(newClase.getValorHora());
            return repository.save(clase);
        }).orElseThrow(() -> new ClaseException(claseId));
    }
}
