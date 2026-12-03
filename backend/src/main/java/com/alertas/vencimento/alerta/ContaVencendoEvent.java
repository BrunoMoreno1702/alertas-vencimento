package com.alertas.vencimento.alerta;

import java.time.LocalDate;

/**
 * Mensagem publicada na fila para cada conta que precisa de alerta.
 * O par (contaId, dataReferencia) identifica o alerta e é a chave da idempotência.
 */
public record ContaVencendoEvent(Long contaId, String descricao, LocalDate vencimento, LocalDate dataReferencia) {
}
