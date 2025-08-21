package com.github.davidtrop.sistema_notas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry // Habilita o suporte a retentativas do Spring
public class SistemaNotasApplication {
    public static void main(String[] args) {
        SpringApplication.run(SistemaNotasApplication.class, args);
    }
}