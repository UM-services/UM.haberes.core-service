package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LiquidacionAcreditadaView;

public interface LiquidacionAcreditadaGateway {

    List<LiquidacionAcreditadaView> porAcreditado(Integer anho, Integer mes);
}
