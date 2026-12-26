package um.haberes.core.hexagonal.etec.hora_escala.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.hora_escala.domain.model.CategoriaEscalaHoraEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.CategoriaEscalaHoraGateway;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;

@Component
@RequiredArgsConstructor
public class CategoriaEscalaHoraGatewayAdapter implements CategoriaEscalaHoraGateway {

    private final GetCategoriaByCategoriaIdUseCase getCategoriaByCategoriaIdUseCase;

    @Override
    public Optional<CategoriaEscalaHoraEtec> porId(Integer categoriaId) {
        if (categoriaId == null) {
            return Optional.empty();
        }
        return getCategoriaByCategoriaIdUseCase.getCategoriaByCategoriaId(categoriaId)
                .map(categoria -> CategoriaEscalaHoraEtec.builder()
                        .categoriaId(categoria.getCategoriaId())
                        .nombre(categoria.getNombre())
                        .etecHoras(categoria.getEtecHoras())
                        .build());
    }
}
