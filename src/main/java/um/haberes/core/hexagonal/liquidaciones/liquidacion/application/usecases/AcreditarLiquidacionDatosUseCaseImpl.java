package um.haberes.core.hexagonal.liquidaciones.liquidacion.application.usecases;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.exception.LiquidacionException;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.AcreditarLiquidacionDatosUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.AcreditarLiquidacionUseCase;

@Component
@RequiredArgsConstructor
public class AcreditarLiquidacionDatosUseCaseImpl implements AcreditarLiquidacionDatosUseCase {

    private final AcreditarLiquidacionUseCase acreditarLiquidacionUseCase;

    @Transactional
    @Override
    public void acreditar(Datos datos) {
        Liquidacion liquidacion = Liquidacion.builder()
                .liquidacionId(datos.liquidacionId())
                .legajoId(datos.legajoId())
                .anho(datos.anho())
                .mes(datos.mes())
                .fechaLiquidacion(datos.fechaLiquidacion())
                .dependenciaId(datos.dependenciaId())
                .salida(datos.salida())
                .totalRemunerativo(datos.totalRemunerativo())
                .totalNoRemunerativo(datos.totalNoRemunerativo())
                .totalDeduccion(datos.totalDeduccion())
                .totalNeto(datos.totalNeto())
                .bloqueado(datos.bloqueado())
                .estado(datos.estado())
                .liquida(datos.liquida())
                .build();
        acreditarLiquidacionUseCase.acreditarLiquidacion(liquidacion, datos.fechaAcreditacion())
                .orElseThrow(() -> new LiquidacionException(datos.liquidacionId()));
    }
}
