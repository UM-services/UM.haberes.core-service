package um.haberes.core.hexagonal.configuracion.empresa.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.configuracion.empresa.application.exception.EmpresaException;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.domain.ports.out.EmpresaRepository;

@ExtendWith(MockitoExtension.class)
class EmpresaServiceTest {

    @Mock
    private EmpresaRepository repository;

    @InjectMocks
    private EmpresaService service;

    @Test
    void normalizaElCuitYGuardaLaEmpresa() {
        Empresa nueva = Empresa.builder()
                .razonSocial("  Universidad de Mendoza ")
                .cuit("30-51859446-6")
                .domicilio(" Boulogne Sur Mer 683 ")
                .build();
        when(repository.findByCuit("30518594466")).thenReturn(Optional.empty());
        when(repository.save(any(Empresa.class))).thenAnswer(invocation -> {
            Empresa guardada = invocation.getArgument(0);
            guardada.setEmpresaId(1L);
            return guardada;
        });

        Empresa resultado = service.add(nueva);

        assertThat(resultado.getEmpresaId()).isEqualTo(1L);
        assertThat(resultado.getRazonSocial()).isEqualTo("Universidad de Mendoza");
        assertThat(resultado.getCuit()).isEqualTo("30518594466");
        assertThat(resultado.getActivo()).isEqualTo((byte) 1);
        verify(repository).save(any(Empresa.class));
    }

    @Test
    void rechazaUnCuitDuplicado() {
        Empresa nueva = Empresa.builder()
                .razonSocial("Universidad de Mendoza")
                .cuit("30518594466")
                .domicilio("Boulogne Sur Mer 683")
                .build();
        when(repository.findByCuit("30518594466"))
                .thenReturn(Optional.of(Empresa.builder().empresaId(9L).build()));

        assertThatThrownBy(() -> service.add(nueva))
                .isInstanceOf(EmpresaException.class)
                .hasMessageContaining("Ya existe");
    }

    @Test
    void rechazaUnCuitConFormatoInvalido() {
        Empresa nueva = Empresa.builder()
                .razonSocial("Universidad de Mendoza")
                .cuit("123")
                .domicilio("Boulogne Sur Mer 683")
                .build();

        assertThatThrownBy(() -> service.add(nueva))
                .isInstanceOf(EmpresaException.class)
                .hasMessageContaining("11 dígitos");
    }

    @Test
    void buscaLaEmpresaActual() {
        Empresa empresa = Empresa.builder().empresaId(1L).build();
        when(repository.findActual()).thenReturn(Optional.of(empresa));

        assertThat(service.findActual()).contains(empresa);
    }
}
