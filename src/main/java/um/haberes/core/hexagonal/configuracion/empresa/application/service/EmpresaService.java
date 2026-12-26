package um.haberes.core.hexagonal.configuracion.empresa.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.empresa.application.exception.EmpresaException;
import um.haberes.core.hexagonal.configuracion.empresa.domain.ports.in.GetEmpresaActualUseCase;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.domain.ports.out.EmpresaRepository;

@Service
@RequiredArgsConstructor
public class EmpresaService implements GetEmpresaActualUseCase {

    private final EmpresaRepository repository;

    @Override
    public Optional<Empresa> findActual() {
        return repository.findActual();
    }

    public Empresa findById(Long empresaId) {
        return repository.findById(empresaId)
                .orElseThrow(() -> new EmpresaException(empresaId));
    }

    @Transactional
    public Empresa add(Empresa empresa) {
        validar(empresa);
        validarCuitUnico(empresa.getCuit(), null);
        empresa.setEmpresaId(null);
        if (empresa.getActivo() == null) {
            empresa.setActivo((byte) 1);
        }
        return repository.save(empresa);
    }

    @Transactional
    public Empresa update(Long empresaId, Empresa empresa) {
        Empresa actual = findById(empresaId);
        validar(empresa);
        validarCuitUnico(empresa.getCuit(), empresaId);
        empresa.setEmpresaId(actual.getEmpresaId());
        if (empresa.getActivo() == null) {
            empresa.setActivo(actual.getActivo());
        }
        return repository.save(empresa);
    }

    private void validar(Empresa empresa) {
        if (empresa == null) {
            throw new EmpresaException("Los datos de la empresa son obligatorios");
        }
        empresa.setRazonSocial(limpiar(empresa.getRazonSocial()));
        empresa.setCuit(limpiar(empresa.getCuit()).replace("-", "").replace(" ", ""));
        empresa.setDomicilio(limpiar(empresa.getDomicilio()));
        empresa.setLocalidad(limpiar(empresa.getLocalidad()));
        empresa.setLogoPath(limpiar(empresa.getLogoPath()));
        empresa.setCertificadoPath(limpiar(empresa.getCertificadoPath()));
        if (empresa.getRazonSocial().isBlank()) {
            throw new EmpresaException("La razón social es obligatoria");
        }
        if (!empresa.getCuit().matches("\\d{11}")) {
            throw new EmpresaException("El CUIT debe tener 11 dígitos");
        }
        if (empresa.getDomicilio().isBlank()) {
            throw new EmpresaException("El domicilio es obligatorio");
        }
    }

    private void validarCuitUnico(String cuit, Long empresaId) {
        repository.findByCuit(cuit)
                .filter(otra -> !esMismaEmpresa(otra, empresaId))
                .ifPresent(otra -> {
                    throw new EmpresaException("Ya existe una empresa con el CUIT " + cuit);
                });
    }

    private boolean esMismaEmpresa(Empresa otra, Long empresaId) {
        return empresaId != null && empresaId.equals(otra.getEmpresaId());
    }

    private String limpiar(String value) {
        return value == null ? "" : value.trim();
    }
}
