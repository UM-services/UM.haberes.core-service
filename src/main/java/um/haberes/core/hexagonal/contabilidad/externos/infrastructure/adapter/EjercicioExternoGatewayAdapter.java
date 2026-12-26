package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.adapter;

import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.application.exception.EjercicioException;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.EjercicioExternoGateway;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.EjercicioClient;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.EjercicioDto;

@Component
@RequiredArgsConstructor
public class EjercicioExternoGatewayAdapter implements EjercicioExternoGateway {
    private final EjercicioClient client;

    @Override
    public Ejercicio findByFecha(OffsetDateTime fecha) {
        var dto = client.findByFecha(fecha);
        if (dto == null) throw new EjercicioException(fecha);
        return Ejercicio.builder().ejercicioId(dto.getEjercicioId()).nombre(dto.getNombre())
                .fechaInicio(dto.getFechaInicio()).fechaFinal(dto.getFechaFinal()).bloqueado(dto.getBloqueado())
                .ordenContableResultado(dto.getOrdenContableResultado())
                .ordenContableBienesUso(dto.getOrdenContableBienesUso()).build();
    }
}
