package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.in.GetAcreditacionPagoByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionPagoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionPagoArchivoGateway;

@Component
@RequiredArgsConstructor
public class AcreditacionPagoArchivoGatewayAdapter implements AcreditacionPagoArchivoGateway {

    private final GetAcreditacionPagoByUniqueUseCase getAcreditacionPagoByUniqueUseCase;

    @Override
    public Optional<AcreditacionPagoView> porUnique(Integer anho, Integer mes, OffsetDateTime fechaPago) {
        return getAcreditacionPagoByUniqueUseCase.getAcreditacionPagoByUnique(anho, mes, fechaPago)
                .map(pago -> new AcreditacionPagoView(pago.getAcreditacionPagoId(), pago.getAnho(),
                        pago.getMes(), pago.getFechaPago(), pago.getTotalSantander(),
                        pago.getTotalOtrosBancos(), pago.getComprobanteIdPago(), pago.getPuntoVentaPago(),
                        pago.getNumeroComprobantePago()));
    }
}
