package um.haberes.core.hexagonal.liquidaciones.excluido.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.model.Excluido;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.out.ExcluidoRepository;
import um.haberes.core.hexagonal.liquidaciones.excluido.infrastructure.persistence.entity.ExcluidoEntity;
import um.haberes.core.hexagonal.liquidaciones.excluido.infrastructure.persistence.repository.JpaExcluidoRepository;

@Component
@RequiredArgsConstructor
public class JpaExcluidoRepositoryAdapter implements ExcluidoRepository {
    private final JpaExcluidoRepository repository;

    @Override
    public List<Excluido> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Excluido> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes).map(this::toDomain);
    }

    @Override
    public Optional<Excluido> findByExcluidoId(Long excluidoId) {
        return repository.findByExcluidoId(excluidoId).map(this::toDomain);
    }

    @Override
    public Excluido save(Excluido excluido) {
        ExcluidoEntity entity = repository.findByExcluidoId(excluido.getExcluidoId())
                .orElseGet(ExcluidoEntity::new);
        entity.setExcluidoId(excluido.getExcluidoId());
        entity.setLegajoId(excluido.getLegajoId());
        entity.setAnho(excluido.getAnho());
        entity.setMes(excluido.getMes());
        entity.setFecha(excluido.getFecha());
        entity.setObservaciones(excluido.getObservaciones());
        return toDomain(repository.save(entity));
    }

    @Override
    public void deleteByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        repository.deleteByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }

    private Excluido toDomain(ExcluidoEntity e) {
        if (e == null) return null;
        return Excluido.builder().excluidoId(e.getExcluidoId()).legajoId(e.getLegajoId()).anho(e.getAnho())
                .mes(e.getMes()).fecha(e.getFecha()).observaciones(e.getObservaciones())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
