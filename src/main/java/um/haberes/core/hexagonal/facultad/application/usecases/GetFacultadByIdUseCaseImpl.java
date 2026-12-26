package um.haberes.core.hexagonal.facultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.facultad.domain.model.Facultad;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.out.FacultadRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetFacultadByIdUseCaseImpl implements GetFacultadByIdUseCase {

    private final FacultadRepository repository;

    @Override
    @Cacheable(cacheNames = "facultadPorId", key = "#id")
    public Optional<Facultad> getById(Integer id) {
        return repository.findById(id);
    }

}
