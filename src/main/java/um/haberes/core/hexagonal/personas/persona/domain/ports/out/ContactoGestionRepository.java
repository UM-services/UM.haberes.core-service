package um.haberes.core.hexagonal.personas.persona.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;

public interface ContactoGestionRepository {
    List<Contacto> findAll();
    List<Contacto> findAllByLegajoIds(List<Long> legajoIds);
    Optional<Contacto> findByLegajoId(Long legajoId);
    Contacto save(Contacto contacto);
    void deleteByLegajoId(Long legajoId);
}
