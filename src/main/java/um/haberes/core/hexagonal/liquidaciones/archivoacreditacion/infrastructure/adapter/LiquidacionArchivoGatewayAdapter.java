package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.AcreditarLiquidacionDatosUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionArchivoGatewayAdapter implements LiquidacionArchivoGateway {

    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    private final AcreditarLiquidacionDatosUseCase acreditarLiquidacionDatosUseCase;

    @Override
    public List<LiquidacionAcreditacion> porPeriodo(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes).stream()
                .map(liquidacion -> LiquidacionAcreditacion.builder()
                        .liquidacionId(liquidacion.getLiquidacionId())
                        .legajoId(liquidacion.getLegajoId())
                        .anho(liquidacion.getAnho())
                        .mes(liquidacion.getMes())
                        .fechaLiquidacion(liquidacion.getFechaLiquidacion())
                        .fechaAcreditacion(liquidacion.getFechaAcreditacion())
                        .dependenciaId(liquidacion.getDependenciaId())
                        .salida(liquidacion.getSalida())
                        .totalRemunerativo(liquidacion.getTotalRemunerativo())
                        .totalNoRemunerativo(liquidacion.getTotalNoRemunerativo())
                        .totalDeduccion(liquidacion.getTotalDeduccion())
                        .totalNeto(liquidacion.getTotalNeto())
                        .bloqueado(liquidacion.getBloqueado())
                        .estado(liquidacion.getEstado())
                        .liquida(liquidacion.getLiquida())
                        .build())
                .toList();
    }

    @Override
    public void acreditar(LiquidacionAcreditacion liquidacion, OffsetDateTime fechaAcreditacion) {
        acreditarLiquidacionDatosUseCase.acreditar(new AcreditarLiquidacionDatosUseCase.Datos(
                liquidacion.getLiquidacionId(), liquidacion.getLegajoId(), liquidacion.getAnho(),
                liquidacion.getMes(), liquidacion.getFechaLiquidacion(), liquidacion.getDependenciaId(),
                liquidacion.getSalida(), liquidacion.getTotalRemunerativo(),
                liquidacion.getTotalNoRemunerativo(), liquidacion.getTotalDeduccion(),
                liquidacion.getTotalNeto(), liquidacion.getBloqueado(), liquidacion.getEstado(),
                liquidacion.getLiquida(), fechaAcreditacion));
    }
}
