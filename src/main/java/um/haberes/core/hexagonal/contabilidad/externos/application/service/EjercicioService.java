package um.haberes.core.hexagonal.contabilidad.externos.application.service;

import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetEjercicioExternoUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.EjercicioExternoGateway;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
public class EjercicioService implements GetEjercicioExternoUseCase {
    private final EjercicioExternoGateway gateway;

    @Override
    public Ejercicio findByPeriodo(Integer anho, Integer mes) {
        return gateway.findByFecha(Periodo.lastDay(anho, mes));
    }

    @Override
    public Ejercicio findByFecha(OffsetDateTime fecha) {
        return gateway.findByFecha(fecha);
    }
}
