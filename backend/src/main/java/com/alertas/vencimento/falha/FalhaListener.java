package com.alertas.vencimento.falha;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.alertas.vencimento.alerta.ContaVencendoEvent;
import com.alertas.vencimento.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Lê a fila de erro e guarda cada mensagem que falhou na tabela falha_processamento,
 * para alguém olhar e reprocessar pela tela.
 */
@Component
public class FalhaListener {

    private static final Logger log = LoggerFactory.getLogger(FalhaListener.class);
    private static final int TAMANHO_MAXIMO_ERRO = 500;

    private final FalhaRepository falhaRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public FalhaListener(FalhaRepository falhaRepository, ObjectMapper objectMapper, Clock clock) {
        this.falhaRepository = falhaRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @RabbitListener(queues = RabbitConfig.FILA_DLQ)
    public void receber(ContaVencendoEvent evento,
                        @Header(name = RepublishMessageRecoverer.X_EXCEPTION_MESSAGE, required = false) String erro)
            throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(evento);

        // a mesma mensagem já está pendente (ex.: clicou 2x em "Verificar")? não duplica a falha
        if (falhaRepository.existsByPayloadAndStatus(payload, StatusFalha.PENDENTE)) {
            log.info("Falha da conta {} já está pendente, mensagem ignorada", evento.contaId());
            return;
        }

        var falha = new FalhaProcessamento(evento.contaId(), payload, resumir(erro), LocalDateTime.now(clock));
        falhaRepository.save(falha);
        log.warn("Mensagem da conta {} foi para a fila de erro: {}", evento.contaId(), falha.getErro());
    }

    private static String resumir(String erro) {
        if (erro == null || erro.isBlank()) {
            return "Erro desconhecido";
        }
        return erro.length() > TAMANHO_MAXIMO_ERRO ? erro.substring(0, TAMANHO_MAXIMO_ERRO) : erro;
    }
}
