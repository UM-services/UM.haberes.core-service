package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.AcreditacionEscrituraUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionArchivoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionArchivoGateway;

@Component
@RequiredArgsConstructor
public class AcreditacionArchivoGatewayAdapter implements AcreditacionArchivoGateway {

    private final AcreditacionEscrituraUseCase acreditacionEscrituraUseCase;

    @Override
    public Optional<AcreditacionArchivoView> porPeriodo(Integer anho, Integer mes) {
        return acreditacionEscrituraUseCase.findByPeriodo(anho, mes)
                .map(acreditacion -> new AcreditacionArchivoView(acreditacion.getAcreditacionId(),
                        acreditacion.getAnho(), acreditacion.getMes(), acreditacion.getAcreditado(),
                        acreditacion.getLimiteNovedades(), acreditacion.getFechaContable(),
                        acreditacion.getOrdenContable(), acreditacion.getSueldosOriginal(),
                        acreditacion.getSueldosAjustados(), acreditacion.getContribucionesPatronales()));
    }

    @Override
    public void actualizar(AcreditacionArchivoView acreditacion) {
        acreditacionEscrituraUseCase.actualizar(acreditacion.getAcreditacionId(), datos(acreditacion));
    }

    @Override
    public void crear(AcreditacionArchivoView acreditacion) {
        acreditacionEscrituraUseCase.crear(datos(acreditacion));
    }

    private static AcreditacionEscrituraUseCase.Datos datos(AcreditacionArchivoView acreditacion) {
        return new AcreditacionEscrituraUseCase.Datos(acreditacion.getAnho(), acreditacion.getMes(),
                acreditacion.getAcreditado(), acreditacion.getLimiteNovedades(),
                acreditacion.getFechaContable(), acreditacion.getOrdenContable(),
                acreditacion.getSueldosOriginal(), acreditacion.getSueldosAjustados(),
                acreditacion.getContribucionesPatronales());
    }
}
