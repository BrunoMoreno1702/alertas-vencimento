package com.alertas.vencimento.notificacao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    boolean existsByContaIdAndDataReferencia(Long contaId, LocalDate dataReferencia);

    List<Notificacao> findAllByOrderByCriadaEmDesc();
}
