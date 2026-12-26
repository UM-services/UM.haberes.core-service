package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.application.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.application.exception.CodigoGrupoException;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.ManageCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.out.CodigoGrupoRepository;

@Service
@RequiredArgsConstructor
public class CodigoGrupoService implements GetCodigoGrupoUseCase, ManageCodigoGrupoUseCase {
    private final CodigoGrupoRepository repository;

    @Override
    @Cacheable(value = "codigos_grupos", key = "#root.target.version()")
    public List<CodigoGrupo> findAll() {
        return repository.findAll();
    }

    @Override
    public String version() {
        long count = repository.count();
        String maxUpdated = repository.findTopByOrderByUpdatedDesc()
                .map(CodigoGrupo::getUpdated).map(LocalDateTime::toString).orElse("");
        String maxId = repository.findTopByOrderByCodigoIdDesc()
                .map(CodigoGrupo::getCodigoId).map(String::valueOf).orElse("");
        return count + "|" + maxUpdated + "|" + maxId;
    }

    @Override
    public List<CodigoGrupo> findAllByNoRemunerativo(Byte noRemunerativo) {
        return repository.findAllByNoRemunerativoOrderByCodigoId(noRemunerativo);
    }

    @Override
    public List<CodigoGrupo> findAllByRemunerativo(Byte remunerativo) {
        return repository.findAllByRemunerativoOrderByCodigoId(remunerativo);
    }

    @Override
    public List<CodigoGrupo> findAllByDeduccion(Byte deduccion) {
        return repository.findAllByDeduccionOrderByCodigoId(deduccion);
    }

    @Override
    public CodigoGrupo findByCodigoId(Integer codigoId) {
        return repository.findByCodigoId(codigoId).orElseThrow(() -> new CodigoGrupoException(codigoId));
    }

    @Override
    @CacheEvict(value = "codigos_grupos", allEntries = true)
    public CodigoGrupo add(CodigoGrupo codigoGrupo) {
        return repository.save(codigoGrupo);
    }

    @Override
    @CacheEvict(value = "codigos_grupos", allEntries = true)
    public CodigoGrupo update(CodigoGrupo newCodigoGrupo, Integer codigoId) {
        return repository.findByCodigoId(codigoId).map(codigoGrupo -> {
            codigoGrupo.setCodigoId(codigoId);
            codigoGrupo.setRemunerativo(newCodigoGrupo.getRemunerativo());
            codigoGrupo.setNoRemunerativo(newCodigoGrupo.getNoRemunerativo());
            codigoGrupo.setDeduccion(newCodigoGrupo.getDeduccion());
            codigoGrupo.setTotal(newCodigoGrupo.getTotal());
            codigoGrupo.setCodigo(newCodigoGrupo.getCodigo());
            return repository.save(codigoGrupo);
        }).orElseThrow(() -> new CodigoGrupoException(codigoId));
    }
}
