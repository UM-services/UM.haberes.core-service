package um.haberes.core.service.facade;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.exception.InasistenciaDescuentoException;
import um.haberes.core.service.InasistenciaDescuentoService;
import um.haberes.core.service.LegajoInasistenciaService;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class LiquidacionEtecService {

    private final LegajoInasistenciaService legajoInasistenciaService;
    private final InasistenciaDescuentoService inasistenciaDescuentoService;

    public LiquidacionEtecService(LegajoInasistenciaService legajoInasistenciaService, InasistenciaDescuentoService inasistenciaDescuentoService) {
        this.legajoInasistenciaService = legajoInasistenciaService;
        this.inasistenciaDescuentoService = inasistenciaDescuentoService;
    }

    public BigDecimal calcularPorcentajeAntiguedad(Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId) {
        BigDecimal porcentajeAntiguedad = new BigDecimal("0.2");
        Integer inasistencias = legajoInasistenciaService.getInasistenciasPorPeriodo(legajoId, anho, mes, facultadId, geograficaId);

        if (inasistencias > 0) {
            try {
                var inasistenciaDescuento = inasistenciaDescuentoService.findByInasistencias(facultadId, geograficaId, inasistencias);
                try {
                    log.debug("InasistenciaDescuentoEntity: {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(inasistenciaDescuento));
                } catch (JacksonException e) {
                    log.debug("InasistenciaDescuentoEntity: null");
                }
                var porcentaje = BigDecimal.ONE.subtract(new BigDecimal(inasistenciaDescuento.getPorcentaje()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP)).setScale(2, RoundingMode.HALF_UP);
                porcentajeAntiguedad = porcentajeAntiguedad.multiply(porcentaje).setScale(2, RoundingMode.HALF_UP);
            } catch (InasistenciaDescuentoException e) {
                log.debug("Sin Configuración de InasistenciaDescuentoEntity -> {}", e.getMessage());
            }
        }
        log.debug("Porcentaje AntiguedadEntity -> {}", porcentajeAntiguedad);
        return porcentajeAntiguedad;
    }

}
