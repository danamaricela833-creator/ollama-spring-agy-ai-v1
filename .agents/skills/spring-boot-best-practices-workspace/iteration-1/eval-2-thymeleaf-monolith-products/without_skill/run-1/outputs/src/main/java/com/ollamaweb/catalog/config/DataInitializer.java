package com.ollamaweb.catalog.config;

import com.ollamaweb.catalog.model.Product;
import com.ollamaweb.catalog.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.saveAll(List.of(
                        new Product(
                                "GPU Workstation RTX 4090",
                                "Tarjeta gráfica de 24 GB VRAM optimizada para inferencia local de modelos LLM con Ollama.",
                                new BigDecimal("1899.99"),
                                8
                        ),
                        new Product(
                                "Mini PC AI Node 64GB",
                                "Estación compacta con 64 GB de memoria unificada y SSD NVMe de 2 TB para ejecución local.",
                                new BigDecimal("1249.50"),
                                15
                        ),
                        new Product(
                                "SSD NVMe PCIe 4.0 4TB",
                                "Unidad de almacenamiento de alta velocidad ideal para bibliotecas de pesos GGUF y datasets.",
                                new BigDecimal("289.00"),
                                32
                        )
                ));
            }
        };
    }
}
