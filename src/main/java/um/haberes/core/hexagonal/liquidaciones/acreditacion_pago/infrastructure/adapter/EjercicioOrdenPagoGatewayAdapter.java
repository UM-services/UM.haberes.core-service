package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.infrastructure.adapter;

import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetEjercicioExternoUseCase;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.EjercicioOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.EjercicioOrdenPagoGateway;

@Component
@RequiredArgsConstructor
public class EjercicioOrdenPagoGatewayAdapter implements EjercicioOrdenPagoGateway {
    private final GetEjercicioExternoUseCase useCase;

    @Override
    public EjercicioOrdenPago findByFecha(OffsetDateTime fecha) {
        var dto = useCase.findByFecha(fecha);
        return EjercicioOrdenPago.builder().ejercicioId(dto.getEjercicioId()).build();
    }
}
