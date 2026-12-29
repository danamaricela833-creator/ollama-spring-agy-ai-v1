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
}
