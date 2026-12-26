package um.haberes.core.hexagonal.personas.persona.infrastructure.web.controller;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ValidateMailUseCase;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ToolControllerTest {

    @Mock
    private ValidateMailUseCase validateMailUseCase;

    @InjectMocks
    private ToolController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void mailvalidate_withValidMail_returnsOkWithTrue() throws Exception {
        when(validateMailUseCase.mailvalidate("test@example.com")).thenReturn(true);
        mockMvc.perform(post("/api/haberes/core/tool/mailvalidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(List.of("test@example.com"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));
    }

    @Test
    void mailvalidate_withInvalidMail_returnsOkWithFalse() throws Exception {
        when(validateMailUseCase.mailvalidate("invalid-mail")).thenReturn(false);
        mockMvc.perform(post("/api/haberes/core/tool/mailvalidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(List.of("invalid-mail"))))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }
}
