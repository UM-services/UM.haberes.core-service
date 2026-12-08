package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;

public interface ReciboRepository {

    Recibo save(Recibo recibo);

    Optional<Recibo> findById(Long reciboId);

    Optional<Recibo> findByCodigoVerificacion(String codigo);

    List<Recibo> findByLegajoAndPeriodo(Long legajoId, Integer anho, Integer mes);

    List<Recibo> findByPeriodo(Integer anho, Integer mes);

    long countByPeriodoAndTipo(Integer anho, Integer mes, String tipo);
}
