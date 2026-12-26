package um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out;

public interface EtecPeriodoAcreditacionGateway {

    boolean estaAcreditado(Integer anho, Integer mes);
}
