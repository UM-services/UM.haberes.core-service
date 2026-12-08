package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboEvento;

public interface ReciboEventoRepository {

    ReciboEvento save(ReciboEvento evento);

    List<ReciboEvento> findByRecibo(Long reciboId);
}
