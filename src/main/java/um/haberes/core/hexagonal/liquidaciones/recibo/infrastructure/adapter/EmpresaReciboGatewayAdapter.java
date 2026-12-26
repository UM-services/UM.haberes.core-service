package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.empresa.domain.ports.in.GetEmpresaActualUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.EmpresaReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.EmpresaReciboGateway;

@Component
@RequiredArgsConstructor
public class EmpresaReciboGatewayAdapter implements EmpresaReciboGateway {

    private final GetEmpresaActualUseCase getEmpresaActualUseCase;

    @Override
    public Optional<EmpresaReciboView> findActual() {
        return getEmpresaActualUseCase.findActual()
                .map(empresa -> new EmpresaReciboView(empresa.getRazonSocial(), empresa.getCuit(),
                        empresa.getDomicilio(), empresa.getLocalidad()));
    }
}
