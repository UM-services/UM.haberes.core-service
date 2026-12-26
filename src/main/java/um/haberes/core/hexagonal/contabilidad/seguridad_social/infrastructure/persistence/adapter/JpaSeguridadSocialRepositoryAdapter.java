package um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.out.SeguridadSocialRepository;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.persistence.entity.SeguridadSocialEntity;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.persistence.repository.JpaSeguridadSocialRepository;

@Component
@RequiredArgsConstructor
public class JpaSeguridadSocialRepositoryAdapter implements SeguridadSocialRepository {
    private final JpaSeguridadSocialRepository repository;

    @Override
    public Optional<SeguridadSocial> findByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes).map(this::toDomain);
    }

    @Override
    public Optional<SeguridadSocial> findBySeguridadSocialId(Long seguridadSocialId) {
        return repository.findBySeguridadSocialId(seguridadSocialId).map(this::toDomain);
    }

    @Override
    public SeguridadSocial save(SeguridadSocial seguridadSocial) {
        SeguridadSocialEntity entity = repository.findBySeguridadSocialId(seguridadSocial.getSeguridadSocialId())
                .orElseGet(SeguridadSocialEntity::new);
        entity.setSeguridadSocialId(seguridadSocial.getSeguridadSocialId());
        entity.setAnho(seguridadSocial.getAnho());
        entity.setMes(seguridadSocial.getMes());
        entity.setCc351(seguridadSocial.getCc351());
        entity.setCc301(seguridadSocial.getCc301());
        entity.setCc352(seguridadSocial.getCc352());
        entity.setCc302(seguridadSocial.getCc302());
        entity.setCc312(seguridadSocial.getCc312());
        entity.setCc028(seguridadSocial.getCc028());
        return toDomain(repository.save(entity));
    }

    private SeguridadSocial toDomain(SeguridadSocialEntity e) {
        if (e == null) return null;
        return SeguridadSocial.builder().seguridadSocialId(e.getSeguridadSocialId()).anho(e.getAnho()).mes(e.getMes())
                .cc351(e.getCc351()).cc301(e.getCc301()).cc352(e.getCc352()).cc302(e.getCc302())
                .cc312(e.getCc312()).cc028(e.getCc028()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
