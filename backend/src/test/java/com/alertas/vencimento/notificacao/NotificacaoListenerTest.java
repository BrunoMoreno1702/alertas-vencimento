package com.alertas.vencimento.notificacao;

import com.alertas.vencimento.alerta.ContaVencendoEvent;
import com.alertas.vencimento.conta.ContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static com.alertas.vencimento.TestData.CLOCK;
import static com.alertas.vencimento.TestData.HOJE;
import static com.alertas.vencimento.TestData.conta;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacaoListenerTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @Mock
    private ContaRepository contaRepository;

    private NotificacaoListener listener;

    private final ContaVencendoEvent evento =
            new ContaVencendoEvent(5L, "Conta de luz", HOJE.plusDays(2), HOJE);

    @BeforeEach
    void setUp() {
        listener = new NotificacaoListener(notificacaoRepository, contaRepository, CLOCK);
    }

    @Test
    void geraNotificacaoNoCaminhoFeliz() {
        when(notificacaoRepository.existsByContaIdAndDataReferencia(5L, HOJE)).thenReturn(false);
        when(contaRepository.findById(5L)).thenReturn(Optional.of(conta(5, "Conta de luz", HOJE.plusDays(2), false, false)));

        listener.receber(evento);

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(notificacaoRepository).save(captor.capture());
        Notificacao salva = captor.getValue();
        assertThat(salva.getContaId()).isEqualTo(5L);
        assertThat(salva.getDataReferencia()).isEqualTo(HOJE);
        assertThat(salva.getMensagem()).isEqualTo("Conta de luz vence em 2 dias");
    }

    @Test
    void segundaMensagemIgualNaoDuplica() {
        when(notificacaoRepository.existsByContaIdAndDataReferencia(5L, HOJE)).thenReturn(true);

        listener.receber(evento);

        verify(notificacaoRepository, never()).save(any());
        verify(contaRepository, never()).findById(any());
    }

    @Test
    void mensagensIguaisAoMesmoTempoNaoDuplicamPorCausaDaChaveUnica() {
        when(notificacaoRepository.existsByContaIdAndDataReferencia(5L, HOJE)).thenReturn(false);
        when(contaRepository.findById(5L)).thenReturn(Optional.of(conta(5, "Conta de luz", HOJE.plusDays(2), false, false)));
        when(notificacaoRepository.save(any())).thenThrow(new DataIntegrityViolationException("uk_notificacao_conta_dia"));

        // não pode lançar exceção, senão a mensagem iria para retentativa e fila de erro à toa
        assertThatCode(() -> listener.receber(evento)).doesNotThrowAnyException();
    }

    @Test
    void lancaExcecaoQuandoForcarErroEstaLigado() {
        when(notificacaoRepository.existsByContaIdAndDataReferencia(5L, HOJE)).thenReturn(false);
        when(contaRepository.findById(5L)).thenReturn(Optional.of(conta(5, "Conta de luz", HOJE.plusDays(2), false, true)));

        assertThatThrownBy(() -> listener.receber(evento))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Erro simulado");
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void montaMensagemConformeOsDias() {
        assertThat(NotificacaoListener.montarMensagem(new ContaVencendoEvent(1L, "Internet", HOJE, HOJE)))
                .isEqualTo("Internet vence hoje");
        assertThat(NotificacaoListener.montarMensagem(new ContaVencendoEvent(1L, "Internet", HOJE.plusDays(1), HOJE)))
                .isEqualTo("Internet vence amanhã");
        assertThat(NotificacaoListener.montarMensagem(new ContaVencendoEvent(1L, "Água", HOJE.minusDays(3), HOJE)))
                .isEqualTo("Água está atrasada há 3 dias");
    }
}
