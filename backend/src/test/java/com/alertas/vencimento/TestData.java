package com.alertas.vencimento;

import com.alertas.vencimento.conta.Conta;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** Dados e relógio fixos usados nos testes. */
public final class TestData {

    public static final LocalDate HOJE = LocalDate.of(2026, 12, 3);
    public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    public static final Clock CLOCK = Clock.fixed(HOJE.atTime(9, 0).atZone(ZONA).toInstant(), ZONA);

    private TestData() {
    }

    public static Conta conta(long id, String descricao, LocalDate vencimento, boolean paga, boolean forcarErro) {
        return new Conta(id, descricao, new BigDecimal("100.00"), vencimento, paga, forcarErro);
    }
}
