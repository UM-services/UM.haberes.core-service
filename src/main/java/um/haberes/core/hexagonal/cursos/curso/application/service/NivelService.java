package um.haberes.core.hexagonal.cursos.curso.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso.domain.model.Nivel;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetNivelUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.out.NivelRepository;

@Service
@RequiredArgsConstructor
public class NivelService implements GetNivelUseCase {
    private final NivelRepository repository;
    @Override public List<Nivel> findAll() { return repository.findAll(); }
}
