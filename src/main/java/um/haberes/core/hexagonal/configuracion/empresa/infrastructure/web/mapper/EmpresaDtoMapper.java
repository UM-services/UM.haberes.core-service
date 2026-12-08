package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto.EmpresaRequest;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto.EmpresaResponse;

@Component
public class EmpresaDtoMapper {

    public Empresa toDomain(EmpresaRequest request) {
        if (request == null) {
            return null;
        }
        return Empresa.builder()
                .razonSocial(request.getRazonSocial())
                .cuit(request.getCuit())
                .domicilio(request.getDomicilio())
                .localidad(request.getLocalidad())
                .logoPath(request.getLogoPath())
                .certificadoPath(request.getCertificadoPath())
                .activo(request.getActivo())
                .build();
    }

    public EmpresaResponse toResponse(Empresa domain) {
        if (domain == null) {
            return null;
        }
        return EmpresaResponse.builder()
                .empresaId(domain.getEmpresaId())
                .razonSocial(domain.getRazonSocial())
                .cuit(domain.getCuit())
                .domicilio(domain.getDomicilio())
                .localidad(domain.getLocalidad())
                .logoPath(domain.getLogoPath())
                .certificadoPath(domain.getCertificadoPath())
                .activo(domain.getActivo())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .build();
    }
}
