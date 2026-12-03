package com.alertas.vencimento.conta;

import java.time.LocalDate;

/**
 * Status calculado na hora a partir da data de hoje, nunca salvo no banco.
 */
public enum StatusConta {
    PAGA,
    ATRASADA,
    VENCENDO,
    EM_DIA;

    static final int DIAS_PARA_ALERTA = 3;

    public static StatusConta calcular(boolean paga, LocalDate vencimento, LocalDate hoje) {
        if (paga) {
            return PAGA;
        }
        if (vencimento.isBefore(hoje)) {
            return ATRASADA;
        }
        if (!vencimento.isAfter(hoje.plusDays(DIAS_PARA_ALERTA))) {
            return VENCENDO;
        }
        return EM_DIA;
    }

    public boolean geraAlerta() {
        return this == VENCENDO || this == ATRASADA;
    }
}
