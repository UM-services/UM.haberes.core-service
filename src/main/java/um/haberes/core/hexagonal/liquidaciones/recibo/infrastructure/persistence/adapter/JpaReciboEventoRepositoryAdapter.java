package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboEvento;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboEventoRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.mapper.ReciboMapper;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.repository.JpaReciboEventoRepository;

@Repository
@RequiredArgsConstructor
public class JpaReciboEventoRepositoryAdapter implements ReciboEventoRepository {

    private final JpaReciboEventoRepository repository;
    private final ReciboMapper mapper;

    @Override
    public ReciboEvento save(ReciboEvento evento) {
        return mapper.toDomain(repository.save(mapper.toEntity(evento)));
    }

    @Override
    public List<ReciboEvento> findByRecibo(Long reciboId) {
        return repository.findAllByReciboIdOrderByFechaAsc(reciboId).stream()
                .map(mapper::toDomain).toList();
    }
}
