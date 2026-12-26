package um.haberes.core.hexagonal.liquidaciones.bono.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.BonoImpresion;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.BonoImpresionRepository;
import um.haberes.core.util.Tool;

@Service
@RequiredArgsConstructor
public class BonoImpresionService {
    private final BonoImpresionRepository repository;

    public BonoImpresion add(BonoImpresion bonoImpresion) {
        bonoImpresion.setFecha(Tool.hourAbsoluteArgentina());
        return repository.save(bonoImpresion);
    }

    public List<BonoImpresion> findAllByLegajoIdAndAnhoAndMesOrderByFechaDesc(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMesOrderByFechaDesc(legajoId, anho, mes);
    }
}
