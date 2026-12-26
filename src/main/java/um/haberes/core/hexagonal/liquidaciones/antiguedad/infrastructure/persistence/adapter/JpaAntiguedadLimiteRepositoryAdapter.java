package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadLimite;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadLimiteRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadLimiteEntity;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository.JpaAntiguedadLimiteRepository;

@Component
@RequiredArgsConstructor
public class JpaAntiguedadLimiteRepositoryAdapter implements AntiguedadLimiteRepository {
    private final JpaAntiguedadLimiteRepository repository;

    @Override
    public Optional<AntiguedadLimite> findByMeses(Integer mesesDocentes) {
        return repository.findByDesdeLessThanEqualAndHastaGreaterThanEqual(mesesDocentes, mesesDocentes)
                .map(this::toDomain);
    }

    private AntiguedadLimite toDomain(AntiguedadLimiteEntity e) {
        if (e == null) return null;
        return AntiguedadLimite.builder().desde(e.getDesde()).hasta(e.getHasta()).porcentaje(e.getPorcentaje()).build();
    }
}
