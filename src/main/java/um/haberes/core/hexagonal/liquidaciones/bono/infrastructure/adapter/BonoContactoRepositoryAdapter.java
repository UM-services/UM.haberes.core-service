package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.ContactoRepository;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ManageContactoUseCase;

@Component
@RequiredArgsConstructor
public class BonoContactoRepositoryAdapter implements ContactoRepository {
    private final ManageContactoUseCase manageContactoUseCase;

    @Override
    public void upsertMailInstitucional(Long legajoId, String mailInstitucional) {
        manageContactoUseCase.upsertMailInstitucional(legajoId, mailInstitucional);
    }
}
