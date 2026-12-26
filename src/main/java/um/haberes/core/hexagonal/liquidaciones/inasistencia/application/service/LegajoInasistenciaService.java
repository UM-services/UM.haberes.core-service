package um.haberes.core.hexagonal.liquidaciones.inasistencia.application.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.LegajoInasistencia;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.in.GetLegajoInasistenciaUseCase;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out.LegajoInasistenciaRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class LegajoInasistenciaService implements GetLegajoInasistenciaUseCase {
    private final LegajoInasistenciaRepository repository;

    @Override
    public Integer getInasistenciasPorPeriodo(Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId) {
        LegajoInasistencia legajoInasistencia = repository
                .findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(legajoId, anho, mes, facultadId, geograficaId)
                .orElse(new LegajoInasistencia());
        try {
            log.debug("LegajoInasistenciaEntity -> {}", JsonMapper.builder()
                    .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                    .findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(legajoInasistencia));
        } catch (JacksonException e) {
            log.debug("LegajoInasistenciaEntity -> null");
        }
        return legajoInasistencia.getCantidadInasistencias();
    }
}
