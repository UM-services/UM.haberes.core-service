package um.haberes.core.hexagonal.personas.persona.application.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.application.exception.ContactoException;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetContactoByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetContactosByLegajoIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ManageContactoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.ContactoGestionRepository;

@Service
@RequiredArgsConstructor
public class ContactoService implements GetContactoByLegajoUseCase, GetContactosByLegajoIdsUseCase, ManageContactoUseCase {
    private final ContactoGestionRepository repository;

    public List<Contacto> findAll() {
        return repository.findAll();
    }

    public List<Contacto> findAllLegajos(List<Long> legajoIds) {
        return repository.findAllByLegajoIds(legajoIds);
    }

    public Contacto findByLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).orElseThrow(() -> new ContactoException(legajoId));
    }

    @Override
    public Optional<Contacto> getContactoByLegajo(Long legajoId) {
        return repository.findByLegajoId(legajoId);
    }

    @Override
    public List<Contacto> getContactosByLegajoIds(List<Long> legajoIds) {
        return repository.findAllByLegajoIds(legajoIds);
    }

    @Override
    public Contacto add(Contacto contacto) {
        return repository.save(contacto);
    }

    @Override
    public Contacto update(Contacto newContacto, Long legajoId) {
        return repository.findByLegajoId(legajoId).map(contacto -> {
            contacto.setFijo(newContacto.getFijo());
            contacto.setMovil(newContacto.getMovil());
            contacto.setMailPersonal(newContacto.getMailPersonal());
            contacto.setMailInstitucional(newContacto.getMailInstitucional());
            return repository.save(contacto);
        }).orElseThrow(() -> new ContactoException(legajoId));
    }

    @Override
    public void delete(Long legajoId) {
        repository.deleteByLegajoId(legajoId);
    }

    @Override
    public void upsertMailInstitucional(Long legajoId, String mailInstitucional) {
        Contacto contacto = repository.findByLegajoId(legajoId)
                .orElseGet(() -> Contacto.builder().legajoId(legajoId).build());
        contacto.setLegajoId(legajoId);
        contacto.setMailInstitucional(mailInstitucional);
        repository.save(contacto);
    }
}
