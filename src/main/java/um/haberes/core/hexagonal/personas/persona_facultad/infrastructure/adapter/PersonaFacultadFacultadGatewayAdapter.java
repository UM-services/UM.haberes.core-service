package um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out.PersonaFacultadFacultadGateway;

@Component
@RequiredArgsConstructor
public class PersonaFacultadFacultadGatewayAdapter implements PersonaFacultadFacultadGateway {

    private final GetFacultadByIdUseCase getFacultadByIdUseCase;

    @Override
    public Optional<FacultadResumen> porId(Integer facultadId) {
        if (facultadId == null) {
            return Optional.empty();
        }
        return getFacultadByIdUseCase.getById(facultadId).map(f -> FacultadResumen.builder()
                .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                .server(f.getServer()).backendServer(f.getBackendServer())
                .backendPort(f.getBackendPort()).dbName(f.getDbName()).dsn(f.getDsn()).build());
    }
}
