package um.haberes.core.hexagonal.personas.persona.domain.ports.in;

import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;

public interface ManageContactoUseCase {
    Contacto add(Contacto contacto);
    Contacto update(Contacto contacto, Long legajoId);
    void delete(Long legajoId);
    void upsertMailInstitucional(Long legajoId, String mailInstitucional);
}
