package um.haberes.core.hexagonal.cursos.lectivo.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.lectivo.application.exception.LectivoException;
import um.haberes.core.hexagonal.cursos.lectivo.domain.model.Lectivo;
import um.haberes.core.hexagonal.cursos.lectivo.domain.ports.in.LectivoUseCase;
import um.haberes.core.hexagonal.cursos.lectivo.domain.ports.out.LectivoRepository;

@Service
@RequiredArgsConstructor
public class LectivoService implements LectivoUseCase {
    private final LectivoRepository repository;
    @Override public List<Lectivo> findAll() { return repository.findAll(); }
    @Override public List<Lectivo> findAllReverse() { return repository.findAllReverse(); }
    @Override public Lectivo findByLectivoId(Integer lectivoId) {
        return repository.findByLectivoId(lectivoId).orElseThrow(() -> new LectivoException(lectivoId));
    }
    @Override public List<Lectivo> saveAll(List<Lectivo> lectivos) { return repository.saveAll(lectivos); }
}
