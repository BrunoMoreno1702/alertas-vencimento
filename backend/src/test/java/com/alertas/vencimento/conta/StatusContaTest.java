package com.alertas.vencimento.conta;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class StatusContaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 3);

    @Test
    void contaPagaEhPagaMesmoVencida() {
        assertThat(StatusConta.calcular(true, HOJE.minusDays(10), HOJE)).isEqualTo(StatusConta.PAGA);
    }

    @Test
    void venceuOntemEhAtrasada() {
        assertThat(StatusConta.calcular(false, HOJE.minusDays(1), HOJE)).isEqualTo(StatusConta.ATRASADA);
    }

    @Test
    void venceHojeEhVencendo() {
        assertThat(StatusConta.calcular(false, HOJE, HOJE)).isEqualTo(StatusConta.VENCENDO);
    }

    @Test
    void venceEmTresDiasEhVencendo() {
        assertThat(StatusConta.calcular(false, HOJE.plusDays(3), HOJE)).isEqualTo(StatusConta.VENCENDO);
    }

    @Test
    void venceEmQuatroDiasEhEmDia() {
        assertThat(StatusConta.calcular(false, HOJE.plusDays(4), HOJE)).isEqualTo(StatusConta.EM_DIA);
    }

    @Test
    void soVencendoEAtrasadaGeramAlerta() {
        assertThat(StatusConta.VENCENDO.geraAlerta()).isTrue();
        assertThat(StatusConta.ATRASADA.geraAlerta()).isTrue();
        assertThat(StatusConta.EM_DIA.geraAlerta()).isFalse();
        assertThat(StatusConta.PAGA.geraAlerta()).isFalse();
    }
}
