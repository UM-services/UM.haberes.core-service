package um.haberes.core.hexagonal.seguridad.infrastructure.web.controller;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.haberes.core.hexagonal.seguridad.application.exception.UsuarioException;
import um.haberes.core.hexagonal.seguridad.application.service.UsuarioService;
import um.haberes.core.hexagonal.seguridad.domain.model.CambiarClaveRequest;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.mapper.UsuarioDtoMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService service;

    private UsuarioController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        controller = new UsuarioController(service, new UsuarioDtoMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Usuario sampleUsuario() {
        Usuario usuario = new Usuario();
        usuario.setLegajoId(100L);
        usuario.setPassword("hash");
        usuario.setBuild(42L);
        usuario.setUsuarioId(9L);
        usuario.setFacultadId(1);
        return usuario;
    }

    private String usuarioBodyJson() throws Exception {
        return JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(sampleUsuario());
    }

    private static final String USUARIO_JSON = """
            {
              "legajoId": 100,
              "password": "hash",
              "lastLog": null,
              "build": 42,
              "usuarioId": 9,
              "facultadId": 1,
              "administrador": 0,
              "created": null,
              "updated": null
            }
            """;

    @Test
    void findByLegajoId_returnsOkWithUsuarioBody() throws Exception {
        when(service.findByLegajoId(100L)).thenReturn(sampleUsuario());

        mockMvc.perform(get("/api/haberes/core/usuario/{legajoId}", 100))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(USUARIO_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void findByLegajoId_whenServiceThrowsUsuarioException_returnsBadRequest() throws Exception {
        when(service.findByLegajoId(99L)).thenThrow(new UsuarioException(99L));

        mockMvc.perform(get("/api/haberes/core/usuario/{legajoId}", 99))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateLastLog_returnsOkWithUsuarioBody() throws Exception {
        when(service.updateLastLog(100L, 42L)).thenReturn(sampleUsuario());

        mockMvc.perform(get("/api/haberes/core/usuario/lastlog/{legajoId}/{build}", 100, 42))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(USUARIO_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void updateLastLog_whenServiceThrowsUsuarioException_returnsBadRequest() throws Exception {
        when(service.updateLastLog(99L, 42L)).thenThrow(new UsuarioException(99L));

        mockMvc.perform(get("/api/haberes/core/usuario/lastlog/{legajoId}/{build}", 99, 42))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAll_returnsResumenWithoutPassword() throws Exception {
        when(service.findAll()).thenReturn(List.of(sampleUsuario()));

        mockMvc.perform(get("/api/haberes/core/usuario/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        [
                          {
                            "legajoId": 100,
                            "usuarioId": 9,
                            "facultadId": 1,
                            "administrador": 0
                          }
                        ]
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void setAdministrador_returnsOkWithResumen() throws Exception {
        Usuario admin = sampleUsuario();
        admin.setAdministrador((byte) 1);
        admin.setFacultadId(null);
        when(service.setAdministrador(100L, 1)).thenReturn(admin);

        mockMvc.perform(put("/api/haberes/core/usuario/{legajoId}/administrador/{administrador}", 100, 1))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "legajoId": 100,
                          "usuarioId": 9,
                          "facultadId": null,
                          "administrador": 1
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void setAdministrador_whenServiceThrowsIllegalArgument_returnsBadRequest() throws Exception {
        when(service.setAdministrador(100L, 1))
                .thenThrow(new IllegalArgumentException("ERROR: Usuario con facultad asignada NO puede ser administrador"));

        mockMvc.perform(put("/api/haberes/core/usuario/{legajoId}/administrador/{administrador}", 100, 1))
                .andExpect(status().isBadRequest());
    }

    @Test
    void isUserValid_returnsOkWithTrueBody() throws Exception {
        when(service.isUserValid(any(Usuario.class))).thenReturn(Boolean.TRUE);

        mockMvc.perform(put("/api/haberes/core/usuario/isuservalid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioBodyJson()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void setPassword_returnsNoContent() throws Exception {
        mockMvc.perform(put("/api/haberes/core/usuario/setpassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioBodyJson()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void cambiarClave_returnsNoContent() throws Exception {
        String body = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(CambiarClaveRequest.builder()
                .legajoId(100L)
                .currentPassword("old")
                .newPassword("new")
                .reClaveNueva("new")
                .build());

        mockMvc.perform(put("/api/haberes/core/usuario/cambiarclave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void cambiarClave_whenServiceThrowsIllegalArgument_returnsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("ERROR: Usuario NO Autenticado"))
                .when(service).cambiarClave(any(CambiarClaveRequest.class));

        String body = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(CambiarClaveRequest.builder()
                .legajoId(100L)
                .currentPassword("wrong")
                .newPassword("new")
                .reClaveNueva("new")
                .build());

        mockMvc.perform(put("/api/haberes/core/usuario/cambiarclave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
