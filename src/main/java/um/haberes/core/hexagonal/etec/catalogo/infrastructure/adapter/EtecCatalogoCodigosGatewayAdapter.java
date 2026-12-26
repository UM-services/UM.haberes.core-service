package um.haberes.core.hexagonal.etec.catalogo.infrastructure.adapter;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.catalogo.domain.ports.out.EtecCatalogoCodigosGateway;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetAllCodigosUseCase;

@Component
@RequiredArgsConstructor
public class EtecCatalogoCodigosGatewayAdapter implements EtecCatalogoCodigosGateway {

    private final GetAllCodigosUseCase getAllCodigosUseCase;

    @Override
    public Set<Integer> codigoIds() {
        return getAllCodigosUseCase.getAllCodigos().stream()
                .map(codigo -> codigo.getCodigoId())
                .collect(Collectors.toSet());
    }
}
