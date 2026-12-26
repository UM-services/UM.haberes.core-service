package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AcreditacionAsientoGateway;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.AcreditacionEscrituraUseCase;

@Component
@RequiredArgsConstructor
public class AcreditacionAsientoGatewayAdapter implements AcreditacionAsientoGateway {

    private final AcreditacionEscrituraUseCase acreditacionEscrituraUseCase;

    @Override
    public Optional<AcreditacionAsiento> porPeriodo(Integer anho, Integer mes) {
        return acreditacionEscrituraUseCase.findByPeriodo(anho, mes)
                .map(acreditacion -> new AcreditacionAsiento(acreditacion.getAcreditacionId(),
                        acreditacion.getAnho(), acreditacion.getMes(), acreditacion.getAcreditado(),
                        acreditacion.getLimiteNovedades(), acreditacion.getFechaContable(),
                        acreditacion.getOrdenContable(), acreditacion.getSueldosOriginal(),
                        acreditacion.getSueldosAjustados(), acreditacion.getContribucionesPatronales()));
    }

    @Override
    public void actualizar(AcreditacionAsiento acreditacion) {
        acreditacionEscrituraUseCase.actualizar(acreditacion.getAcreditacionId(),
                new AcreditacionEscrituraUseCase.Datos(acreditacion.getAnho(), acreditacion.getMes(),
                        acreditacion.getAcreditado(), acreditacion.getLimiteNovedades(),
                        acreditacion.getFechaContable(), acreditacion.getOrdenContable(),
                        acreditacion.getSueldosOriginal(), acreditacion.getSueldosAjustados(),
                        acreditacion.getContribucionesPatronales()));
    }
}
