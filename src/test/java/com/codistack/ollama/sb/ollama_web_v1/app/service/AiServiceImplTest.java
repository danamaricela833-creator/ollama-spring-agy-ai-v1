package com.codistack.ollama.sb.ollama_web_v1.app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceImplTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private AiServiceImpl aiService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);

        aiService = new AiServiceImpl(chatClientBuilder);
    }

    @Test
    void generateShouldInvokeChatClientWithSpanishProgrammingSystemPromptAndUserPrompt() {
        String prompt = "¿Qué es Spring AI?";
        String expectedResponse = "Spring AI es un framework para integrar modelos de IA en Spring.";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String actualResponse = aiService.generate(prompt);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(chatClientBuilder).build();
        verify(chatClient).prompt();
        verify(requestSpec).system(
                "Eres un asistente experto en programación. Responde en español. "
                        + "Sé claro, preciso y didáctico. Evita razonamientos innecesariamente extensos."
        );
        verify(requestSpec).user(prompt);
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }

    @Test
    void greetingShouldInvokeChatClientWithMandarinSystemPromptAndGreetingUserPrompt() {
        String name = "Maricela";
        String expectedResponse = "你好世界，Maricela！";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String actualResponse = aiService.greeting(name);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(chatClientBuilder).build();
        verify(chatClient).prompt();
        verify(requestSpec).system("responde siempre en mandarin y en 5 lineas y abajo su traduccion en español");
        verify(requestSpec).user("Dime hola mundo con mi nombre: Maricela");
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }

    @Test
    void askJavaSpringExpertShouldInvokeChatClientWithExpertSystemPromptAndUserPrompt() {
        String userPrompt = "¿Cuál es la diferencia entre @Component y @Service en Spring Boot?";
        String expectedResponse = "@Service es una especialización de @Component pensada para la capa de negocio.";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String actualResponse = aiService.askJavaSpringExpert(userPrompt);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(chatClientBuilder).build();
        verify(chatClient).prompt();
        verify(requestSpec).system("""
                /no_think
                Eres un experto en Java y Spring Boot. Responde de forma clara y simple.\
                """);
        verify(requestSpec).user(userPrompt);
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }
}
