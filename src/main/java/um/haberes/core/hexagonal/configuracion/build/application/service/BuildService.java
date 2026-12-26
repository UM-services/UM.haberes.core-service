package um.haberes.core.hexagonal.configuracion.build.application.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.build.application.exception.BuildException;
import um.haberes.core.hexagonal.configuracion.build.domain.model.Build;
import um.haberes.core.hexagonal.configuracion.build.domain.ports.in.BuildUseCase;
import um.haberes.core.hexagonal.configuracion.build.domain.ports.out.BuildRepository;

@Service
@RequiredArgsConstructor
public class BuildService implements BuildUseCase {
    private final BuildRepository repository;
    @Override public Build findLast() { return repository.findLast().orElseThrow(BuildException::new); }
    @Override public Build add(Build build) { return repository.save(build); }
}
