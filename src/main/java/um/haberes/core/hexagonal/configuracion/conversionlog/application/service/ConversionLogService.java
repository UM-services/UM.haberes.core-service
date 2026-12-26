package um.haberes.core.hexagonal.configuracion.conversionlog.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.model.ConversionLog;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.ports.in.ConversionLogUseCase;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.ports.out.ConversionLogRepository;

@Service
@RequiredArgsConstructor
public class ConversionLogService implements ConversionLogUseCase {
    private final ConversionLogRepository repository;
    @Override public List<ConversionLog> findAll() { return repository.findAll(); }
    @Override public ConversionLog add(ConversionLog conversionLog) { return repository.save(conversionLog); }
}
