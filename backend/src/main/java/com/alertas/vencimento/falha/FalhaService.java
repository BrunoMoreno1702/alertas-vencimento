package com.alertas.vencimento.falha;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.alertas.vencimento.alerta.ContaVencendoEvent;
import com.alertas.vencimento.config.RabbitConfig;
import com.alertas.vencimento.conta.ContaRepository;
import com.alertas.vencimento.erro.NaoEncontradoException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FalhaService {

    private final FalhaRepository falhaRepository;
    private final ContaRepository contaRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public FalhaService(FalhaRepository falhaRepository, ContaRepository contaRepository,
                        RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.falhaRepository = falhaRepository;
        this.contaRepository = contaRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public List<FalhaProcessamento> listarPendentes() {
        return falhaRepository.findByStatusOrderByCriadaEmDesc(StatusFalha.PENDENTE);
    }

    /**
     * Sem @Transactional de propósito: a conta precisa estar salva (commit feito) ANTES de publicar
     * a mensagem. Senão o consumidor poderia ler a conta ainda com forcarErro = true e falhar de novo.
     */
    public void reprocessar(Long id) throws JsonProcessingException {
        FalhaProcessamento falha = falhaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Falha " + id + " não encontrada"));

        // simula que o problema foi corrigido
        contaRepository.findById(falha.getContaId()).ifPresent(conta -> {
            conta.setForcarErro(false);
            contaRepository.save(conta);
        });

        ContaVencendoEvent evento = objectMapper.readValue(falha.getPayload(), ContaVencendoEvent.class);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_VENCENDO, evento);

        falha.marcarReprocessada();
        falhaRepository.save(falha);
    }
}
