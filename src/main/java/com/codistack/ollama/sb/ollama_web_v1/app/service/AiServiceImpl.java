package com.codistack.ollama.sb.ollama_web_v1.app.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiServiceImpl implements AiService {

    private static final String GENERATE_SYSTEM_PROMPT = """
            Eres un asistente experto en programación. \
            Responde en español. Sé claro, preciso y didáctico. \
            Evita razonamientos innecesariamente extensos.\
            """;

    private static final String GREETING_SYSTEM_PROMPT =
            "responde siempre en mandarin y en 5 lineas y abajo su traduccion en español";

    private static final String JAVA_SPRING_EXPERT_SYSTEM_PROMPT = """
            /no_think
            Eres un experto en Java y Spring Boot. Responde de forma clara y simple.\
            """;

    private final ChatClient chatClient;

    public AiServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String generate(String prompt) {
        return chatClient.prompt()
                .system(GENERATE_SYSTEM_PROMPT)
                .user(prompt)
                .call()
                .content();
    }

    @Override
    public String greeting(String name) {
        return chatClient.prompt()
                .system(GREETING_SYSTEM_PROMPT)
                .user("Dime hola mundo con mi nombre: " + name)
                .call()
                .content();
    }

    @Override
    public String askJavaSpringExpert(String userPrompt) {
        return chatClient.prompt()
                .system(JAVA_SPRING_EXPERT_SYSTEM_PROMPT)
                .user(userPrompt)
                .call()
                .content();
    }
}
