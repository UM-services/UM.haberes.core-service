package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.dto.CuentaResponse;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.dto.EjercicioResponse;

@Component
public class ExternoDtoMapper {
    public EjercicioResponse toResponse(Ejercicio e) {
        if (e == null) return null;
        return EjercicioResponse.builder().ejercicioId(e.getEjercicioId()).nombre(e.getNombre())
                .fechaInicio(e.getFechaInicio()).fechaFinal(e.getFechaFinal()).bloqueado(e.getBloqueado())
                .ordenContableResultado(e.getOrdenContableResultado())
                .ordenContableBienesUso(e.getOrdenContableBienesUso()).build();
    }

    public CuentaResponse toResponse(Cuenta c) {
        if (c == null) return null;
        return CuentaResponse.builder().numeroCuenta(c.getNumeroCuenta()).nombre(c.getNombre())
                .integradora(c.getIntegradora()).grado(c.getGrado()).grado1(c.getGrado1()).grado2(c.getGrado2())
                .grado3(c.getGrado3()).grado4(c.getGrado4()).geograficaId(c.getGeograficaId())
                .fechaBloqueo(c.getFechaBloqueo()).visible(c.getVisible()).cuentaContableId(c.getCuentaContableId())
                .build();
    }
}
