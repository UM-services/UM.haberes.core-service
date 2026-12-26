package um.haberes.core.hexagonal.personas.dependencia.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.out.GeograficaDependenciaGateway;

@Component
@RequiredArgsConstructor
public class GeograficaDependenciaGatewayAdapter implements GeograficaDependenciaGateway {

    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;

    @Override
    public Optional<GeograficaResumen> porId(Integer geograficaId) {
        if (geograficaId == null) {
            return Optional.empty();
        }
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId).map(g -> GeograficaResumen.builder()
                .geograficaId(g.getGeograficaId())
                .nombre(g.getNombre())
                .reducido(g.getReducido())
                .desarraigo(g.getDesarraigo())
                .geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                .build());
    }
}
