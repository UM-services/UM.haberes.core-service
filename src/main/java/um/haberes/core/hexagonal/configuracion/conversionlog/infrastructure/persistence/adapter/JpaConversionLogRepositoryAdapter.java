package um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.model.ConversionLog;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.ports.out.ConversionLogRepository;
import um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.persistence.entity.ConversionLogEntity;
import um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.persistence.repository.JpaConversionLogRepository;

@Component
@RequiredArgsConstructor
public class JpaConversionLogRepositoryAdapter implements ConversionLogRepository {
    private final JpaConversionLogRepository repository;
    @Override public List<ConversionLog> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public ConversionLog save(ConversionLog c) { return toDomain(repository.save(new ConversionLogEntity(c.getVersion(), c.getAnho(), c.getMes()))); }
    private ConversionLog toDomain(ConversionLogEntity e) {
        if (e == null) return null;
        return ConversionLog.builder().version(e.getVersion()).anho(e.getAnho()).mes(e.getMes())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
