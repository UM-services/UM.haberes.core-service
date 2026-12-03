package um.haberes.core.hexagonal.liquidaciones.afip.application.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.in.GenerarArchivoAfipUseCase;

@Service
@RequiredArgsConstructor
public class AfipService {

    private final GenerarArchivoAfipUseCase generarArchivoAfipUseCase;

    public ArchivoAfip generar(Integer anho, Integer mes, VarianteAfip variante) {
        return generarArchivoAfipUseCase.generar(anho, mes, variante);
    }
}
