package com.alertas.vencimento.conta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaResponse(Long id, String descricao, BigDecimal valor, LocalDate vencimento, StatusConta status) {

    public static ContaResponse de(Conta conta, LocalDate hoje) {
        return new ContaResponse(conta.getId(), conta.getDescricao(), conta.getValor(),
                conta.getVencimento(), conta.status(hoje));
    }
}
