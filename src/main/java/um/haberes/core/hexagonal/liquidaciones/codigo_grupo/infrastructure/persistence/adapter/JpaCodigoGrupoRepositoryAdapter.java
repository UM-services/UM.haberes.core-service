package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.AfipConceptoCodigoGrupo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupoCodigo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.out.CodigoGrupoRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.infrastructure.persistence.entity.CodigoGrupoEntity;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.infrastructure.persistence.repository.JpaCodigoGrupoRepository;

@Component
@RequiredArgsConstructor
public class JpaCodigoGrupoRepositoryAdapter implements CodigoGrupoRepository {
    private final JpaCodigoGrupoRepository repository;
    private final GetCodigoByIdUseCase getCodigoByIdUseCase;

    @Override
    public List<CodigoGrupo> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<CodigoGrupo> findAllByNoRemunerativoOrderByCodigoId(Byte noRemunerativo) {
        return repository.findAllByNoRemunerativoOrderByCodigoId(noRemunerativo).stream().map(this::toDomain).toList();
    }

    @Override
    public List<CodigoGrupo> findAllByRemunerativoOrderByCodigoId(Byte remunerativo) {
        return repository.findAllByRemunerativoOrderByCodigoId(remunerativo).stream().map(this::toDomain).toList();
    }

    @Override
    public List<CodigoGrupo> findAllByDeduccionOrderByCodigoId(Byte deduccion) {
        return repository.findAllByDeduccionOrderByCodigoId(deduccion).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<CodigoGrupo> findByCodigoId(Integer codigoId) {
        return repository.findByCodigoId(codigoId).map(this::toDomain);
    }

    @Override
    public Optional<CodigoGrupo> findTopByOrderByUpdatedDesc() {
        return repository.findTopByOrderByUpdatedDesc().map(this::toDomain);
    }

    @Override
    public Optional<CodigoGrupo> findTopByOrderByCodigoIdDesc() {
        return repository.findTopByOrderByCodigoIdDesc().map(this::toDomain);
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public CodigoGrupo save(CodigoGrupo codigoGrupo) {
        CodigoGrupoEntity entity = repository.findByCodigoId(codigoGrupo.getCodigoId()).orElseGet(CodigoGrupoEntity::new);
        entity.setCodigoId(codigoGrupo.getCodigoId());
        entity.setRemunerativo(codigoGrupo.getRemunerativo());
        entity.setNoRemunerativo(codigoGrupo.getNoRemunerativo());
        entity.setDeduccion(codigoGrupo.getDeduccion());
        entity.setTotal(codigoGrupo.getTotal());
        return toDomain(repository.save(entity), codigoGrupo.getCodigo());
    }

    private CodigoGrupo toDomain(CodigoGrupoEntity e) {
        if (e == null) return null;
        var c = e.getCodigoId() == null ? null : getCodigoByIdUseCase.getCodigoById(e.getCodigoId()).orElse(null);
        AfipConceptoCodigoGrupo primer = null;
        AfipConceptoCodigoGrupo segundo = null;
        if (c != null) {
            if (c.getAfipConceptoSueldoPrimerSemestre() != null) {
                var a = c.getAfipConceptoSueldoPrimerSemestre();
                primer = AfipConceptoCodigoGrupo.builder().afipConceptoSueldoId(a.getAfipConceptoSueldoId())
                        .descripcion(a.getDescripcion()).asignado(a.getAsignado())
                        .created(a.getCreated()).updated(a.getUpdated()).build();
            }
            if (c.getAfipConceptoSueldoSegundoSemestre() != null) {
                var a = c.getAfipConceptoSueldoSegundoSemestre();
                segundo = AfipConceptoCodigoGrupo.builder().afipConceptoSueldoId(a.getAfipConceptoSueldoId())
                        .descripcion(a.getDescripcion()).asignado(a.getAsignado())
                        .created(a.getCreated()).updated(a.getUpdated()).build();
            }
        }
        CodigoGrupoCodigo codigo = c == null ? null : CodigoGrupoCodigo.builder()
                .codigoId(c.getCodigoId()).nombre(c.getNombre()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .transferible(c.getTransferible())
                .afipConceptoSueldoIdPrimerSemestre(c.getAfipConceptoSueldoIdPrimerSemestre())
                .afipConceptoSueldoIdSegundoSemestre(c.getAfipConceptoSueldoIdSegundoSemestre())
                .afipConceptoSueldoPrimerSemestre(primer)
                .afipConceptoSueldoSegundoSemestre(segundo)
                .created(c.getCreated()).updated(c.getUpdated()).build();
        return toDomain(e, codigo);
    }

    private CodigoGrupo toDomain(CodigoGrupoEntity e, CodigoGrupoCodigo codigo) {
        if (e == null) return null;
        return CodigoGrupo.builder().codigoId(e.getCodigoId()).remunerativo(e.getRemunerativo())
                .noRemunerativo(e.getNoRemunerativo()).deduccion(e.getDeduccion()).total(e.getTotal())
                .codigo(codigo).created(e.getCreated()).updated(e.getUpdated()).build();
    }

}
