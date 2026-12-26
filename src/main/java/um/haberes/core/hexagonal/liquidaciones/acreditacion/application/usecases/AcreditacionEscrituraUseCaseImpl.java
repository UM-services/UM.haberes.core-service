package um.haberes.core.hexagonal.liquidaciones.acreditacion.application.usecases;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.model.Acreditacion;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.AcreditacionEscrituraUseCase;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.out.AcreditacionRepository;

@Component
@RequiredArgsConstructor
public class AcreditacionEscrituraUseCaseImpl implements AcreditacionEscrituraUseCase {

    private final AcreditacionRepository acreditacionRepository;

    @Override
    public Optional<Acreditacion> findByPeriodo(Integer anho, Integer mes) {
        return acreditacionRepository.findByAnhoAndMes(anho, mes);
    }

    @Override
    public Acreditacion crear(Datos datos) {
        return acreditacionRepository.create(toDomain(datos));
    }

    @Override
    public Optional<Acreditacion> actualizar(Long acreditacionId, Datos datos) {
        return acreditacionRepository.update(acreditacionId, toDomain(datos));
    }

    private static Acreditacion toDomain(Datos datos) {
        return Acreditacion.builder()
                .anho(datos.anho())
                .mes(datos.mes())
                .acreditado(datos.acreditado())
                .limiteNovedades(datos.limiteNovedades())
                .fechaContable(datos.fechaContable())
                .ordenContable(datos.ordenContable())
                .sueldosOriginal(datos.sueldosOriginal())
                .sueldosAjustados(datos.sueldosAjustados())
                .contribucionesPatronales(datos.contribucionesPatronales())
                .build();
    }
}
