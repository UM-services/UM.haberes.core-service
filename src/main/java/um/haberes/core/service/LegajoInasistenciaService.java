package um.haberes.core.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import um.haberes.core.model.LegajoInasistenciaEntity;
import um.haberes.core.repository.JpaLegajoInasistenciaRepository;

@Service
@Slf4j
public class LegajoInasistenciaService {

    private final JpaLegajoInasistenciaRepository repository;

    @Autowired
    public LegajoInasistenciaService(JpaLegajoInasistenciaRepository repository) {
        this.repository = repository;
    }

    public Integer getInasistenciasPorPeriodo(Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId) {
        LegajoInasistenciaEntity legajoInasistencia = repository.findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(legajoId, anho, mes, facultadId, geograficaId).orElse(new LegajoInasistenciaEntity());
        try {
            log.debug("LegajoInasistenciaEntity -> {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(legajoInasistencia));
        } catch (JacksonException e) {
            log.debug("LegajoInasistenciaEntity -> null");
        }
        return legajoInasistencia.getCantidadInasistencias();
    }

}
