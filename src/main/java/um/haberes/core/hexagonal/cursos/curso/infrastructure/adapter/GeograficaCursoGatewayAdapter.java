package um.haberes.core.hexagonal.cursos.curso.infrastructure.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.out.GeograficaCursoGateway;

@Component
@RequiredArgsConstructor
public class GeograficaCursoGatewayAdapter implements GeograficaCursoGateway {

    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;

    @Override
    public Optional<GeograficaResumen> porId(Integer geograficaId) {
        if (geograficaId == null) return Optional.empty();
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId).map(g -> GeograficaResumen.builder()
                .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build());
    }
}
