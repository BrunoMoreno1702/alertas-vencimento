package com.alertas.vencimento.alerta;

import com.alertas.vencimento.config.RabbitConfig;
import com.alertas.vencimento.conta.ContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;

import static com.alertas.vencimento.TestData.CLOCK;
import static com.alertas.vencimento.TestData.HOJE;
import static com.alertas.vencimento.TestData.conta;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificadorVencimentosTest {

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    private VerificadorVencimentos verificador;

    @BeforeEach
    void setUp() {
        verificador = new VerificadorVencimentos(contaRepository, rabbitTemplate, CLOCK);
    }

    @Test
    void publicaSoParaContasVencendoOuAtrasadas() {
        when(contaRepository.findByPagaFalse()).thenReturn(List.of(
                conta(1, "Academia", HOJE.plusDays(10), false, false),    // em dia
                conta(2, "Conta de luz", HOJE.plusDays(2), false, false), // vencendo
                conta(3, "Conta de água", HOJE.minusDays(3), false, false) // atrasada
        ));

        int publicadas = verificador.verificar();

        assertThat(publicadas).isEqualTo(2);
        ArgumentCaptor<ContaVencendoEvent> captor = ArgumentCaptor.forClass(ContaVencendoEvent.class);
        verify(rabbitTemplate, times(2)).convertAndSend(
                eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.ROUTING_KEY_VENCENDO), captor.capture());

        assertThat(captor.getAllValues())
                .extracting(ContaVencendoEvent::contaId)
                .containsExactly(2L, 3L);
        assertThat(captor.getAllValues())
                .allMatch(evento -> evento.dataReferencia().equals(HOJE));
    }

    @Test
    void naoPublicaNadaQuandoNaoHaContasParaAlertar() {
        when(contaRepository.findByPagaFalse()).thenReturn(List.of(
                conta(1, "Academia", HOJE.plusDays(10), false, false)
        ));

        int publicadas = verificador.verificar();

        assertThat(publicadas).isZero();
        verify(rabbitTemplate, times(0)).convertAndSend(any(String.class), any(String.class), any(Object.class));
    }
}
