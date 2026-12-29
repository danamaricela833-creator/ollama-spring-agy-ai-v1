package com.codistack.ollama.sb.ollama_web_v1.app.controller;

import com.codistack.ollama.sb.ollama_web_v1.app.service.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiService aiService;

    @Test
    void generateShouldUseDefaultPromptWhenQueryParamIsMissing() throws Exception {
        String defaultPrompt = "¿Qué es Spring AI?";
        when(aiService.generate(defaultPrompt)).thenReturn("Respuesta por defecto");

        mockMvc.perform(get("/api/ai/generate"))
                .andExpect(status().isOk())
                .andExpect(content().string("Respuesta por defecto"));

        verify(aiService).generate(defaultPrompt);
    }

    @Test
    void generateShouldUseCustomPromptWhenQueryParamIsProvided() throws Exception {
        String customPrompt = "Explica inyección de dependencias";
        when(aiService.generate(customPrompt)).thenReturn("Explicación de DI");

        mockMvc.perform(get("/api/ai/generate").param("prompt", customPrompt))
                .andExpect(status().isOk())
                .andExpect(content().string("Explicación de DI"));

        verify(aiService).generate(customPrompt);
    }

    @Test
    void greetingShouldUseDefaultNameWhenQueryParamIsMissing() throws Exception {
        when(aiService.greeting("Maricela")).thenReturn("Saludo para Maricela");

        mockMvc.perform(get("/api/ai/greeting"))
                .andExpect(status().isOk())
                .andExpect(content().string("Saludo para Maricela"));

        verify(aiService).greeting("Maricela");
    }

    @Test
    void greetingShouldUseCustomNameWhenQueryParamIsProvided() throws Exception {
        when(aiService.greeting("Ana")).thenReturn("Saludo para Ana");

        mockMvc.perform(get("/api/ai/greeting").param("name", "Ana"))
                .andExpect(status().isOk())
                .andExpect(content().string("Saludo para Ana"));

        verify(aiService).greeting("Ana");
    }

    @Test
    void askJavaSpringExpertShouldAcceptAndReturnTextPlain() throws Exception {
        String userPrompt = "¿Cómo funciona la inyección por constructor en Spring Boot?";
        String expectedResponse = "Spring inyecta automáticamente las dependencias declaradas en el constructor.";
        when(aiService.askJavaSpringExpert(userPrompt)).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/ai/expert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(userPrompt))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(expectedResponse));

        verify(aiService).askJavaSpringExpert(userPrompt);
    }
}
