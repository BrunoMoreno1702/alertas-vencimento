package com.alertas.vencimento.notificacao;

import com.alertas.vencimento.alerta.ContaVencendoEvent;
import com.alertas.vencimento.config.RabbitConfig;
import com.alertas.vencimento.conta.Conta;
import com.alertas.vencimento.conta.ContaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class NotificacaoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoListener.class);

    private final NotificacaoRepository notificacaoRepository;
    private final ContaRepository contaRepository;
    private final Clock clock;

    public NotificacaoListener(NotificacaoRepository notificacaoRepository, ContaRepository contaRepository, Clock clock) {
        this.notificacaoRepository = notificacaoRepository;
        this.contaRepository = contaRepository;
        this.clock = clock;
    }

    /**
     * Se este método lançar exceção, o Spring tenta de novo (3x com backoff, ver application.yml)
     * e depois manda a mensagem para a fila de erro.
     */
    @RabbitListener(queues = RabbitConfig.FILA_VENCENDO)
    public void receber(ContaVencendoEvent evento) {
        // idempotência: já existe alerta dessa conta nesse dia? então ignora sem erro
        if (notificacaoRepository.existsByContaIdAndDataReferencia(evento.contaId(), evento.dataReferencia())) {
            log.info("Notificação da conta {} em {} já existe, mensagem ignorada", evento.contaId(), evento.dataReferencia());
            return;
        }

        Conta conta = contaRepository.findById(evento.contaId())
                .orElseThrow(() -> new IllegalStateException("Conta " + evento.contaId() + " não existe"));

        if (conta.isForcarErro()) {
            throw new IllegalStateException("Erro simulado ao gerar alerta da conta " + conta.getId());
        }

        var notificacao = new Notificacao(conta.getId(), evento.dataReferencia(), montarMensagem(evento),
                LocalDateTime.now(clock));
        try {
            notificacaoRepository.save(notificacao);
            log.info("Notificação criada: {}", notificacao.getMensagem());
        } catch (DataIntegrityViolationException e) {
            // duas mensagens iguais processadas ao mesmo tempo: a chave única do banco barra a segunda
            log.info("Notificação da conta {} em {} já existe (chave única), mensagem ignorada",
                    evento.contaId(), evento.dataReferencia());
        }
    }

    static String montarMensagem(ContaVencendoEvent evento) {
        long dias = ChronoUnit.DAYS.between(evento.dataReferencia(), evento.vencimento());
        String descricao = evento.descricao();
        if (dias == 0) {
            return descricao + " vence hoje";
        }
        if (dias == 1) {
            return descricao + " vence amanhã";
        }
        if (dias > 1) {
            return descricao + " vence em " + dias + " dias";
        }
        if (dias == -1) {
            return descricao + " venceu ontem";
        }
        return descricao + " está atrasada há " + (-dias) + " dias";
    }
}
