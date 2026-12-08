package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.entity.EmpresaEntity;

@Component
public class EmpresaMapper {

    public EmpresaEntity toEntity(Empresa domain) {
        if (domain == null) {
            return null;
        }
        EmpresaEntity entity = new EmpresaEntity();
        entity.setEmpresaId(domain.getEmpresaId());
        entity.setRazonSocial(value(domain.getRazonSocial()));
        entity.setCuit(value(domain.getCuit()));
        entity.setDomicilio(value(domain.getDomicilio()));
        entity.setLocalidad(value(domain.getLocalidad()));
        entity.setLogoPath(value(domain.getLogoPath()));
        entity.setCertificadoPath(value(domain.getCertificadoPath()));
        entity.setActivo(domain.getActivo() == null ? (byte) 1 : domain.getActivo());
        return entity;
    }

    public Empresa toDomain(EmpresaEntity entity) {
        if (entity == null) {
            return null;
        }
        return Empresa.builder()
                .empresaId(entity.getEmpresaId())
                .razonSocial(value(entity.getRazonSocial()))
                .cuit(value(entity.getCuit()))
                .domicilio(value(entity.getDomicilio()))
                .localidad(value(entity.getLocalidad()))
                .logoPath(value(entity.getLogoPath()))
                .certificadoPath(value(entity.getCertificadoPath()))
                .activo(entity.getActivo() == null ? (byte) 1 : entity.getActivo())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
