package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadPeriodo;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadPeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository.JpaAntiguedadPeriodoRepository;

@Component
@RequiredArgsConstructor
public class JpaAntiguedadPeriodoRepositoryAdapter implements AntiguedadPeriodoRepository {
    private final JpaAntiguedadPeriodoRepository repository;

    @Override
    public Optional<AntiguedadPeriodo> findTopByLegajoIdAndPeriodoLessThanOrderByPeriodoDesc(Long legajoId, Long periodo) {
        return repository.findTopByLegajoIdAndPeriodoLessThanOrderByPeriodoDesc(legajoId, periodo).map(this::toDomain);
    }

    @Override
    public Optional<AntiguedadPeriodo> findTopByLegajoIdAndPeriodoLessThanEqualOrderByPeriodoDesc(Long legajoId, Long periodo) {
        return repository.findTopByLegajoIdAndPeriodoLessThanEqualOrderByPeriodoDesc(legajoId, periodo).map(this::toDomain);
    }

    private AntiguedadPeriodo toDomain(AntiguedadPeriodoEntity e) {
        if (e == null) return null;
        return AntiguedadPeriodo.builder()
                .antiguedadId(e.getAntiguedadId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .mesesDocentes(e.getMesesDocentes()).mesesAdministrativos(e.getMesesAdministrativos())
                .mesesEtec(e.getMesesEtec()).periodo(e.getPeriodo())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
