package com.alertas.vencimento.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "contas";
    public static final String FILA_VENCENDO = "contas.vencendo";
    public static final String ROUTING_KEY_VENCENDO = "vencendo";

    public static final String EXCHANGE_DLX = "contas.dlx";
    public static final String FILA_DLQ = "contas.vencendo.dlq";
    public static final String ROUTING_KEY_DLQ = "vencendo.dlq";

    @Bean
    DirectExchange contasExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    Queue filaVencendo() {
        // se uma mensagem for rejeitada, o RabbitMQ manda para a exchange de erro (DLX)
        return QueueBuilder.durable(FILA_VENCENDO)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_DLQ)
                .build();
    }

    @Bean
    Binding bindingVencendo() {
        return BindingBuilder.bind(filaVencendo()).to(contasExchange()).with(ROUTING_KEY_VENCENDO);
    }

    @Bean
    DirectExchange dlxExchange() {
        return new DirectExchange(EXCHANGE_DLX);
    }

    @Bean
    Queue filaDlq() {
        return QueueBuilder.durable(FILA_DLQ).build();
    }

    @Bean
    Binding bindingDlq() {
        return BindingBuilder.bind(filaDlq()).to(dlxExchange()).with(ROUTING_KEY_DLQ);
    }

    /** Usa o ObjectMapper do Spring, que escreve datas como "2026-12-05" em vez de [2026,12,5]. */
    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * Depois das 3 tentativas, publica a mensagem na fila de erro junto com o motivo da falha
     * (header "x-exception-message"). Sem isso, a mensagem chegaria na DLQ sem dizer o que deu errado.
     */
    @Bean
    MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(rabbitTemplate, EXCHANGE_DLX, ROUTING_KEY_DLQ);
    }
}
