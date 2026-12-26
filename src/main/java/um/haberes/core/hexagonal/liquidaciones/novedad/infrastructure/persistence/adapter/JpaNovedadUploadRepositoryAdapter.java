package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadUpload;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadUploadRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadUploadEntity;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository.JpaNovedadUploadRepository;

@Component
@RequiredArgsConstructor
public class JpaNovedadUploadRepositoryAdapter implements NovedadUploadRepository {
    private final JpaNovedadUploadRepository repository;

    @Override public List<NovedadUpload> findAllByAnhoAndMesAndPendiente(Integer anho, Integer mes, Byte pendiente) {
        return repository.findAllByAnhoAndMesAndPendiente(anho, mes, pendiente,
                Sort.by("codigoId").ascending().and(Sort.by("legajoId").ascending())).stream().map(this::toDomain).toList();
    }
    @Override public NovedadUpload save(NovedadUpload n) {
        return toDomain(repository.save(toEntity(n)));
    }
    @Override public List<NovedadUpload> saveAll(List<NovedadUpload> novedades) {
        return repository.saveAll(novedades.stream().map(this::toEntity).toList()).stream().map(this::toDomain).toList();
    }
    @Override public void deleteAllByPendiente(Byte pendiente) {
        repository.deleteAllByPendiente(pendiente);
    }
    private NovedadUpload toDomain(NovedadUploadEntity e) {
        if (e == null) return null;
        return NovedadUpload.builder()
                .novedadUploadId(e.getNovedadUploadId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .codigoId(e.getCodigoId()).dependenciaId(e.getDependenciaId()).importe(e.getImporte())
                .value(e.getValue()).pendiente(e.getPendiente()).persona(e.getPersona())
                .codigo(e.getCodigo()).dependencia(e.getDependencia())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
    private NovedadUploadEntity toEntity(NovedadUpload d) {
        if (d == null) return null;
        NovedadUploadEntity e = new NovedadUploadEntity();
        e.setNovedadUploadId(d.getNovedadUploadId());
        e.setLegajoId(d.getLegajoId());
        e.setAnho(d.getAnho());
        e.setMes(d.getMes());
        e.setCodigoId(d.getCodigoId());
        e.setDependenciaId(d.getDependenciaId());
        e.setImporte(d.getImporte());
        e.setValue(d.getValue());
        e.setPendiente(d.getPendiente());
        e.setPersona((um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity) d.getPersona());
        e.setCodigo((um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.CodigoEntity) d.getCodigo());
        e.setDependencia((um.haberes.core.hexagonal.personas.dependencia.infrastructure.persistence.entity.DependenciaEntity) d.getDependencia());
        return e;
    }
}
