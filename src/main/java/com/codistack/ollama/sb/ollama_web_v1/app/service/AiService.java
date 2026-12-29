package com.codistack.ollama.sb.ollama_web_v1.app.service;

/**
 * Contrato de servicio para interactuar con el modelo de lenguaje configurado en Spring AI.
 */
public interface AiService {

    /**
     * Genera una respuesta técnica en español a partir del prompt proporcionado.
     *
     * @param prompt consulta o instrucción enviada por el usuario
     * @return texto generado por el modelo de IA
     */
    String generate(String prompt);

    /**
     * Genera un saludo en mandarín de cinco líneas seguido de su traducción al español.
     *
     * @param name nombre de la persona a saludar
     * @return saludo generado por el modelo de IA
     */
    String greeting(String name);

    /**
     * Responde consultas sobre Java y Spring Boot actuando como un experto en el ecosistema.
     *
     * @param userPrompt consulta enviada por el usuario
     * @return respuesta clara y simple generada por el modelo de IA
     */
    String askJavaSpringExpert(String userPrompt);
}
