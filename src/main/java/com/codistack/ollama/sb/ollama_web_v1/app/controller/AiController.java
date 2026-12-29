package com.codistack.ollama.sb.ollama_web_v1.app.controller;

import com.codistack.ollama.sb.ollama_web_v1.app.service.AiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/generate")
    public String generate(@RequestParam(defaultValue = "¿Qué es Spring AI?") String prompt) {
        return aiService.generate(prompt);
    }

    @GetMapping("/greeting")
    public String greeting(@RequestParam(defaultValue = "Maricela") String name) {
        return aiService.greeting(name);
    }
}
