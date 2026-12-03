package com.alertas.vencimento.falha;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.alertas.vencimento.alerta.ContaVencendoEvent;
import com.alertas.vencimento.config.RabbitConfig;
import com.alertas.vencimento.conta.Conta;
import com.alertas.vencimento.conta.ContaRepository;
import com.alertas.vencimento.erro.NaoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDateTime;
import java.util.Optional;

import static com.alertas.vencimento.TestData.HOJE;
import static com.alertas.vencimento.TestData.conta;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FalhaServiceTest {

    @Mock
    private FalhaRepository falhaRepository;

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private FalhaService falhaService;

    @BeforeEach
    void setUp() {
        falhaService = new FalhaService(falhaRepository, contaRepository, rabbitTemplate, objectMapper);
    }

    @Test
    void reprocessarDesligaForcarErroRepublicaEMarcaReprocessada() throws Exception {
        var eventoOriginal = new ContaVencendoEvent(5L, "Internet", HOJE, HOJE);
        var falha = new FalhaProcessamento(5L, objectMapper.writeValueAsString(eventoOriginal),
                "Erro simulado", LocalDateTime.now());
        Conta conta = conta(5, "Internet", HOJE, false, true);
        when(falhaRepository.findById(1L)).thenReturn(Optional.of(falha));
        when(contaRepository.findById(5L)).thenReturn(Optional.of(conta));

        falhaService.reprocessar(1L);

        assertThat(conta.isForcarErro()).isFalse();
        assertThat(falha.getStatus()).isEqualTo(StatusFalha.REPROCESSADA);

        // a conta tem que ser salva ANTES de publicar, senão o consumidor pode ler o forcarErro antigo
        InOrder ordem = inOrder(contaRepository, rabbitTemplate, falhaRepository);
        ordem.verify(contaRepository).save(conta);
        ordem.verify(rabbitTemplate).convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_VENCENDO, eventoOriginal);
        ordem.verify(falhaRepository).save(falha);
    }

    @Test
    void reprocessarFalhaInexistenteLancaNaoEncontrado() {
        when(falhaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> falhaService.reprocessar(99L))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Falha 99 não encontrada");
        verify(rabbitTemplate, never()).convertAndSend(any(String.class), any(String.class), any(Object.class));
    }
}
