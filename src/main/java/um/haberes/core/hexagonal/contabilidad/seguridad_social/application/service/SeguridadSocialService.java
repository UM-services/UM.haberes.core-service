package um.haberes.core.hexagonal.contabilidad.seguridad_social.application.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.application.exception.SeguridadSocialException;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in.GetSeguridadSocialUseCase;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in.ManageSeguridadSocialUseCase;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.out.SeguridadSocialRepository;

@Service
@RequiredArgsConstructor
public class SeguridadSocialService implements GetSeguridadSocialUseCase, ManageSeguridadSocialUseCase {
    private final SeguridadSocialRepository repository;

    @Override
    public SeguridadSocial findByUnique(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes).orElseThrow(() -> new SeguridadSocialException(anho, mes));
    }

    @Override
    public Optional<SeguridadSocial> findByUniqueOpcional(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes);
    }

    @Override
    public SeguridadSocial add(SeguridadSocial seguridadSocial) {
        return repository.save(seguridadSocial);
    }

    @Override
    public SeguridadSocial update(SeguridadSocial newSeguridadSocial, Long seguridadSocialId) {
        return repository.findBySeguridadSocialId(seguridadSocialId).map(seguridadSocial -> {
            seguridadSocial.setAnho(newSeguridadSocial.getAnho());
            seguridadSocial.setMes(newSeguridadSocial.getMes());
            seguridadSocial.setCc351(newSeguridadSocial.getCc351());
            seguridadSocial.setCc301(newSeguridadSocial.getCc301());
            seguridadSocial.setCc352(newSeguridadSocial.getCc352());
            seguridadSocial.setCc302(newSeguridadSocial.getCc302());
            seguridadSocial.setCc312(newSeguridadSocial.getCc312());
            seguridadSocial.setCc028(newSeguridadSocial.getCc028());
            return repository.save(seguridadSocial);
        }).orElseThrow(() -> new SeguridadSocialException(seguridadSocialId));
    }
}
