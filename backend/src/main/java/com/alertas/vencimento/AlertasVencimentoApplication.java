package com.alertas.vencimento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

@SpringBootApplication
@EnableScheduling
public class AlertasVencimentoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlertasVencimentoApplication.class, args);
    }

    /** Relógio injetável: nos testes dá para fixar o "hoje". */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
