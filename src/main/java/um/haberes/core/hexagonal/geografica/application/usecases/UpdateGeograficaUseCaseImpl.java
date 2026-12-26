package um.haberes.core.hexagonal.geografica.application.usecases;

import um.haberes.core.hexagonal.geografica.domain.model.Geografica;
import um.haberes.core.hexagonal.geografica.domain.ports.in.UpdateGeograficaUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.out.GeograficaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateGeograficaUseCaseImpl implements UpdateGeograficaUseCase {

    private final GeograficaRepository geograficaRepository;

    @Override
    @CacheEvict(cacheNames = "geograficaPorId", allEntries = true)
    public Optional<Geografica> updateGeografica(Integer id, Geografica geografica) {
        return geograficaRepository.update(id, geografica);
    }
}
