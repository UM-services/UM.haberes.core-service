package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;
import um.haberes.core.hexagonal.personas.persona.domain.model.ContactoMail;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.ContactoGestionRepository;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.ContactoRepository;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.ContactoEntity;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository.JpaContactoRepository;

@Component
@RequiredArgsConstructor
public class ContactoRepositoryAdapter implements ContactoRepository, ContactoGestionRepository {
    private final JpaContactoRepository repository;

    @Override
    public Optional<ContactoMail> findMailByLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).map(e -> ContactoMail.builder()
                .legajoId(e.getLegajoId()).mailPersonal(e.getMailPersonal())
                .mailInstitucional(e.getMailInstitucional()).build());
    }

    @Override
    public void saveAll(List<ContactoMail> contactos) {
        List<ContactoEntity> entities = new ArrayList<>();
        for (ContactoMail contacto : contactos) {
            ContactoEntity entity = repository.findByLegajoId(contacto.getLegajoId()).orElseGet(ContactoEntity::new);
            entity.setLegajoId(contacto.getLegajoId());
            if (contacto.getMailPersonal() != null) entity.setMailPersonal(contacto.getMailPersonal());
            if (contacto.getMailInstitucional() != null) entity.setMailInstitucional(contacto.getMailInstitucional());
            entities.add(entity);
        }
        repository.saveAll(entities);
    }

    @Override
    public List<Contacto> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Contacto> findAllByLegajoIds(List<Long> legajoIds) {
        return repository.findAllByLegajoIdIn(legajoIds).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Contacto> findByLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).map(this::toDomain);
    }

    @Override
    public Contacto save(Contacto contacto) {
        ContactoEntity entity = repository.findByLegajoId(contacto.getLegajoId()).orElseGet(ContactoEntity::new);
        entity.setLegajoId(contacto.getLegajoId());
        entity.setFijo(contacto.getFijo());
        entity.setMovil(contacto.getMovil());
        entity.setMailPersonal(contacto.getMailPersonal());
        entity.setMailInstitucional(contacto.getMailInstitucional());
        return toDomain(repository.save(entity));
    }

    @Override
    public void deleteByLegajoId(Long legajoId) {
        repository.deleteByLegajoId(legajoId);
    }

    private Contacto toDomain(ContactoEntity e) {
        if (e == null) return null;
        return Contacto.builder().legajoId(e.getLegajoId()).fijo(e.getFijo()).movil(e.getMovil())
                .mailPersonal(e.getMailPersonal()).mailInstitucional(e.getMailInstitucional())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
