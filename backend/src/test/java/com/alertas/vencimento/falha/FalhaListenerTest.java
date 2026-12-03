package com.alertas.vencimento.falha;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.alertas.vencimento.alerta.ContaVencendoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.alertas.vencimento.TestData.CLOCK;
import static com.alertas.vencimento.TestData.HOJE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FalhaListenerTest {

    @Mock
    private FalhaRepository falhaRepository;

    private FalhaListener listener;

    private final ContaVencendoEvent evento = new ContaVencendoEvent(5L, "Internet", HOJE, HOJE);

    @BeforeEach
    void setUp() {
        var objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        listener = new FalhaListener(falhaRepository, objectMapper, CLOCK);
    }

    @Test
    void salvaFalhaPendenteComOMotivoDoErro() throws Exception {
        when(falhaRepository.existsByPayloadAndStatus(anyString(), eq(StatusFalha.PENDENTE))).thenReturn(false);

        listener.receber(evento, "Erro simulado ao gerar alerta da conta 5");

        ArgumentCaptor<FalhaProcessamento> captor = ArgumentCaptor.forClass(FalhaProcessamento.class);
        verify(falhaRepository).save(captor.capture());
        FalhaProcessamento falha = captor.getValue();
        assertThat(falha.getContaId()).isEqualTo(5L);
        assertThat(falha.getStatus()).isEqualTo(StatusFalha.PENDENTE);
        assertThat(falha.getErro()).isEqualTo("Erro simulado ao gerar alerta da conta 5");
        assertThat(falha.getPayload()).contains("\"contaId\":5");
    }

    @Test
    void mesmaFalhaJaPendenteNaoDuplica() throws Exception {
        when(falhaRepository.existsByPayloadAndStatus(anyString(), eq(StatusFalha.PENDENTE))).thenReturn(true);

        listener.receber(evento, "Erro simulado");

        verify(falhaRepository, never()).save(any());
    }
}
