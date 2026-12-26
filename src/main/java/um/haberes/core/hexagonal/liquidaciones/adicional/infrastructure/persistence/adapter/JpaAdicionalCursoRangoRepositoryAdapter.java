package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.AdicionalCursoRangoRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.AdicionalCursoRangoEntity;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository.JpaAdicionalCursoRangoRepository;

@Component
@RequiredArgsConstructor
public class JpaAdicionalCursoRangoRepositoryAdapter implements AdicionalCursoRangoRepository {
    private final JpaAdicionalCursoRangoRepository repository;
    @Override public List<AdicionalCursoRango> findAllByAdicionalCursoTablaIdOrderByHorasDesde(Long id) {
        return repository.findAllByAdicionalCursoTablaIdOrderByHorasDesde(id).stream().map(this::toDomain).toList();
    }
    @Override public Optional<AdicionalCursoRango> findByAdicionalCursoRangoId(Long id) {
        return repository.findByAdicionalCursoRangoId(id).map(this::toDomain);
    }
    @Override public AdicionalCursoRango save(AdicionalCursoRango r) {
        return toDomain(repository.save(toEntity(r)));
    }
    @Override public void deleteByAdicionalCursoRangoId(Long id) {
        repository.deleteByAdicionalCursoRangoId(id);
    }
    private AdicionalCursoRango toDomain(AdicionalCursoRangoEntity e) {
        if (e == null) return null;
        return AdicionalCursoRango.builder().adicionalCursoRangoId(e.getAdicionalCursoRangoId())
                .horasDesde(e.getHorasDesde()).horasHasta(e.getHorasHasta()).porcentaje(e.getPorcentaje())
                .adicionalCursoTablaId(e.getAdicionalCursoTablaId()).created(e.getCreated()).updated(e.getUpdated())
                .build();
    }
    private AdicionalCursoRangoEntity toEntity(AdicionalCursoRango r) {
        if (r == null) return null;
        AdicionalCursoRangoEntity e = new AdicionalCursoRangoEntity();
        e.setAdicionalCursoRangoId(r.getAdicionalCursoRangoId());
        e.setHorasDesde(r.getHorasDesde());
        e.setHorasHasta(r.getHorasHasta());
        e.setPorcentaje(r.getPorcentaje());
        e.setAdicionalCursoTablaId(r.getAdicionalCursoTablaId());
        return e;
    }
}
