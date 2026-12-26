package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

public interface CalculateAntiguedadUseCase {
    void calculate(Long legajoId, Integer anho, Integer mes);
}
