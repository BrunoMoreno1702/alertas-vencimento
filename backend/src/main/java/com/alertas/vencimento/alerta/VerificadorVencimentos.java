package com.alertas.vencimento.alerta;

import com.alertas.vencimento.config.RabbitConfig;
import com.alertas.vencimento.conta.Conta;
import com.alertas.vencimento.conta.ContaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class VerificadorVencimentos {

    private static final Logger log = LoggerFactory.getLogger(VerificadorVencimentos.class);

    private final ContaRepository contaRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Clock clock;

    public VerificadorVencimentos(ContaRepository contaRepository, RabbitTemplate rabbitTemplate, Clock clock) {
        this.contaRepository = contaRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.clock = clock;
    }

    /** Todo dia às 8h. */
    @Scheduled(cron = "0 0 8 * * *")
    public void verificarAgendado() {
        verificar();
    }

    /** Publica um evento para cada conta não paga que está vencendo ou atrasada. */
    public int verificar() {
        LocalDate hoje = LocalDate.now(clock);
        int publicadas = 0;

        for (Conta conta : contaRepository.findByPagaFalse()) {
            if (conta.status(hoje).geraAlerta()) {
                var evento = new ContaVencendoEvent(conta.getId(), conta.getDescricao(), conta.getVencimento(), hoje);
                rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_VENCENDO, evento);
                publicadas++;
            }
        }

        log.info("Verificação de vencimentos: {} mensagem(ns) publicada(s)", publicadas);
        return publicadas;
    }
}
