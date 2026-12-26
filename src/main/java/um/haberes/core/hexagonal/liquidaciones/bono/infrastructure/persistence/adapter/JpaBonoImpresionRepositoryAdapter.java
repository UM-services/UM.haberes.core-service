package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.BonoImpresion;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.BonoImpresionRepository;
import um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.persistence.entity.BonoImpresionEntity;
import um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.persistence.repository.JpaBonoImpresionRepository;

@Component
@RequiredArgsConstructor
public class JpaBonoImpresionRepositoryAdapter implements BonoImpresionRepository {
    private final JpaBonoImpresionRepository repository;

    @Override
    public BonoImpresion save(BonoImpresion bonoImpresion) {
        return toDomain(repository.save(toEntity(bonoImpresion)));
    }

    @Override
    public List<BonoImpresion> findAllByLegajoIdAndAnhoAndMesOrderByFechaDesc(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMesOrderByFechaDesc(legajoId, anho, mes).stream().map(this::toDomain).toList();
    }

    private BonoImpresionEntity toEntity(BonoImpresion d) {
        if (d == null) return null;
        BonoImpresionEntity e = new BonoImpresionEntity();
        e.setBonoImpresionId(d.getBonoImpresionId());
        e.setLegajoId(d.getLegajoId());
        e.setAnho(d.getAnho() == null ? 0 : d.getAnho());
        e.setMes(d.getMes() == null ? 0 : d.getMes());
        e.setLegajoIdSolicitud(d.getLegajoIdSolicitud());
        e.setFecha(d.getFecha());
        e.setIpAddress(d.getIpAddress());
        return e;
    }

    private BonoImpresion toDomain(BonoImpresionEntity e) {
        if (e == null) return null;
        return BonoImpresion.builder().bonoImpresionId(e.getBonoImpresionId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).legajoIdSolicitud(e.getLegajoIdSolicitud())
                .fecha(e.getFecha()).ipAddress(e.getIpAddress())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
