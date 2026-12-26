package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoPersistido;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosEscrituraPort;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.AsientoSueldosClient;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoLineaResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoResponse;

@Component
@RequiredArgsConstructor
public class AsientoSueldosEscrituraAdapter implements AsientoSueldosEscrituraPort {
    private final AsientoSueldosClient client;

    @Override
    public AsientoPersistido registrar(OffsetDateTime fecha, Integer numero, String vinculo, String concepto,
            List<AsientoSueldosLinea> lineas) {
        return toDomain(client.registrar(new AsientoSueldosExternoRequest(fecha, numero, vinculo, concepto,
                lineas.stream().map(this::toRequest).toList())));
    }

    @Override
    public AsientoPersistido consultar(OffsetDateTime fecha, Integer orden) {
        return toDomain(client.consultar(fecha, orden));
    }

    @Override
    public void eliminar(OffsetDateTime fecha, Integer orden) {
        client.eliminar(fecha, orden);
    }

    private AsientoSueldosExternoLinea toRequest(AsientoSueldosLinea linea) {
        return new AsientoSueldosExternoLinea(linea.numeroCuenta(), linea.debita(), linea.importe(), linea.concepto());
    }

    private AsientoPersistido toDomain(AsientoSueldosExternoResponse response) {
        if (response == null) return null;
        List<AsientoSueldosLinea> lineas = response.lineas() == null ? List.of()
                : response.lineas().stream().map(this::toDomain).toList();
        return new AsientoPersistido(response.fecha() == null ? null : response.fecha().toLocalDate(),
                response.orden(), response.vinculo(), lineas, response.totalDebe(), response.totalHaber(),
                response.cuadra());
    }

    private AsientoSueldosLinea toDomain(AsientoSueldosExternoLineaResponse linea) {
        return new AsientoSueldosLinea(linea.numeroCuenta(), linea.nombreCuenta(), linea.debita(),
                linea.importe(), linea.concepto(), false, linea.importe());
    }
}
