package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.mapper.ReciboMapper;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.repository.JpaReciboRepository;

@Repository
@RequiredArgsConstructor
public class JpaReciboRepositoryAdapter implements ReciboRepository {

    private final JpaReciboRepository repository;
    private final ReciboMapper mapper;

    @Override
    public Recibo save(Recibo recibo) {
        return mapper.toDomain(repository.save(mapper.toEntity(recibo)));
    }

    @Override
    public Optional<Recibo> findById(Long reciboId) {
        return repository.findByReciboId(reciboId).map(mapper::toDomain);
    }

    @Override
    public Optional<Recibo> findByCodigoVerificacion(String codigo) {
        return repository.findByCodigoVerificacion(codigo).map(mapper::toDomain);
    }

    @Override
    public List<Recibo> findByLegajoAndPeriodo(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMesOrderByFechaEmisionDesc(legajoId, anho, mes)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Recibo> findByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesOrderByFechaEmisionDesc(anho, mes).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public long countByPeriodoAndTipo(Integer anho, Integer mes, String tipo) {
        return repository.countByAnhoAndMesAndTipo(anho, mes, tipo);
    }
}
